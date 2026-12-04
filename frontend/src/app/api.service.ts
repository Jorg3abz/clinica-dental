import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Appointment, AuthResponse, Availability, AvailabilityBlock, ClinicalRecord, ClinicInfo, DentalService, Dentist, Profile } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api';
  services() { return this.http.get<DentalService[]>(`${this.base}/public/servicios`); }
  dentists() { return this.http.get<Dentist[]>(`${this.base}/public/odontologos`); }
  availability(dentistId: string, date: string) { return this.http.get<Availability>(`${this.base}/public/odontologos/${dentistId}/disponibilidad`, { params: { fecha: date } }); }
  clinic() { return this.http.get<ClinicInfo>(`${this.base}/clinica`); }
  register(body: { firstName: string; lastName: string; email: string; password: string }) { return this.http.post<AuthResponse>(`${this.base}/auth/registro`, body); }
  login(body: { email: string; password: string }) { return this.http.post<AuthResponse>(`${this.base}/auth/iniciar-sesion`, body); }
  forgotPassword(email: string) { return this.http.post<{ message: string }>(`${this.base}/auth/recuperar-contrasena`, { email }); }
  resetPassword(token: string, newPassword: string) { return this.http.post<void>(`${this.base}/auth/restablecer-contrasena`, { token, newPassword }); }
  appointments(admin = false) { return this.http.get<Appointment[]>(`${this.base}/${admin ? 'admin' : 'paciente'}/citas`); }
  book(body: { serviceId: string; dentistId: string; startsAt: string }) { return this.http.post<Appointment>(`${this.base}/paciente/citas`, body); }
  changeAppointment(id: string, status: Appointment['status']) { return this.http.put<Appointment>(`${this.base}/admin/citas/${id}/estado`, { status }); }
  cancelAppointment(id: string) { return this.http.post<Appointment>(`${this.base}/paciente/citas/${id}/cancelar`, {}); }
  rescheduleAppointment(id: string, startsAt: string, admin = false) { return this.http.put<Appointment>(`${this.base}/${admin?'admin':'paciente'}/citas/${id}/reprogramar`, { startsAt }); }
  servicesAdmin() { return this.http.get<DentalService[]>(`${this.base}/admin/servicios`); }
  createService(body: { name: string; description: string; approximatePrice: number }) { return this.http.post(`${this.base}/admin/servicios`, body); }
  updateService(id: string, body: { name: string; description: string; approximatePrice: number }) { return this.http.put(`${this.base}/admin/servicios/${id}`, body); }
  deleteService(id: string) { return this.http.delete<void>(`${this.base}/admin/servicios/${id}`); }
  dentistsAdmin() { return this.http.get<Dentist[]>(`${this.base}/admin/odontologos`); }
  createDentist(body: { fullName: string; specialty: string; experience: string; schedule: string; workingDays: string[]; startTime: string; endTime: string }) { return this.http.post(`${this.base}/admin/odontologos`, body); }
  updateDentist(id: string, body: { fullName: string; specialty: string; experience: string; schedule: string; workingDays: string[]; startTime: string; endTime: string }) { return this.http.put(`${this.base}/admin/odontologos/${id}`, body); }
  uploadDentistPhoto(id: string, file: File) { const data = new FormData(); data.append("foto", file); return this.http.post<Dentist>("/api/admin/odontologos/" + id + "/foto", data); }
  deleteDentist(id: string) { return this.http.delete<void>(`${this.base}/admin/odontologos/${id}`); }
  blocks() { return this.http.get<AvailabilityBlock[]>(`${this.base}/admin/bloqueos`); }
  createBlock(body: { dentistId: string; startsAt: string; endsAt: string; reason: string }) { return this.http.post<AvailabilityBlock>(`${this.base}/admin/bloqueos`, body); }
  deleteBlock(id: string) { return this.http.delete<void>(`${this.base}/admin/bloqueos/${id}`); }
  createClinicalRecord(id: string, body: { diagnosis: string; treatment: string; observations: string; prescription: string; amount: number }) { return this.http.post(`${this.base}/admin/citas/${id}/historial`, body); }
  history() { return this.http.get<ClinicalRecord[]>(`${this.base}/paciente/historial`); }
  prescription(id: string) { return this.http.get(`${this.base}/paciente/historial/${id}/receta.pdf`, { responseType: 'blob' }); }
  profile() { return this.http.get<Profile>(`${this.base}/paciente/perfil`); }
  updateProfile(body: { firstName: string; lastName: string; phone: string }) { return this.http.put<Profile>(`${this.base}/paciente/perfil`, body); }
  users() { return this.http.get<Profile[]>(`${this.base}/admin/usuarios`); }
  updateUserActive(id: string, value: boolean) { return this.http.put<Profile>(`${this.base}/admin/usuarios/${id}/activo?value=${value}`, {}); }
  report(from: string, to: string) { return this.http.get<{ from: string; to: string; completed: number; cancelled: number; pending: number; income: number }>(`${this.base}/admin/reportes?desde=${from}&hasta=${to}`); }
}
