package com.clinicadental.catalog;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DentistPhotoService {
 public record Photo(byte[] content,String contentType){}
 private static final long MAX_BYTES=5L*1024*1024;
 private final Path directory;
 public DentistPhotoService(@Value("${app.dentist-photo-directory:uploads/dentists}") String directory){this.directory=Path.of(directory).toAbsolutePath().normalize();}
 public String store(UUID dentistId,MultipartFile file){
  if(file==null||file.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Selecciona una imagen.");
  if(file.getSize()>MAX_BYTES)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La imagen no puede superar 5 MB.");
  try{byte[] bytes=file.getBytes();String ext=extension(bytes);String name=dentistId+ext;Files.createDirectories(directory);Files.write(directory.resolve(name),bytes);return name;}
  catch(ResponseStatusException error){throw error;}catch(IOException error){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"No se pudo guardar la foto.",error);}
 }
 public Photo read(String name){
  if(name==null||!name.matches("[0-9a-fA-F-]{36}\\.(jpg|png)"))throw new ResponseStatusException(HttpStatus.NOT_FOUND);
  try{return new Photo(Files.readAllBytes(directory.resolve(name)),name.endsWith(".png")?"image/png":"image/jpeg");}
  catch(IOException error){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Foto no encontrada.");}
 }
 public void delete(String name){if(name==null||!name.matches("[0-9a-fA-F-]{36}\\.(jpg|png)"))return;try{Files.deleteIfExists(directory.resolve(name));}catch(IOException ignored){}}
 private static String extension(byte[] b){
  boolean png=b.length>=8&&b[0]==(byte)0x89&&b[1]==0x50&&b[2]==0x4e&&b[3]==0x47&&b[4]==0x0d&&b[5]==0x0a&&b[6]==0x1a&&b[7]==0x0a;
  boolean jpg=b.length>=3&&b[0]==(byte)0xff&&b[1]==(byte)0xd8&&b[2]==(byte)0xff;
  if(png)return ".png";if(jpg)return ".jpg";throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Usa una imagen JPG o PNG válida.");
 }
}