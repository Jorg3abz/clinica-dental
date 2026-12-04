import { Component, computed, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AbstractControl, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from './api.service';
import { AuthService } from './auth.service';
import { Appointment, AvailabilityBlock, ClinicalRecord, DentalService, Dentist, Profile } from './models';

type RescheduleAvailability = { date: string; slots: string[]; state: 'idle'|'loading'|'ready'|'error' };

@Component({ selector: 'app-auth-page', standalone: true, imports: [CommonModule, ReactiveFormsModule, RouterLink], templateUrl: './auth-page.component.html', styles: [] })
export class AuthPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder); private readonly api = inject(ApiService); readonly auth = inject(AuthService); private readonly router = inject(Router);
  readonly mode = signal<'login'|'register'|'forgot'|'reset'>(new URLSearchParams(location.search).has('token') ? 'reset' : 'login');
  readonly busy = signal(false); readonly notice = signal(''); readonly isError = signal(false);
  readonly appointments = signal<Appointment[]>([]); readonly services = signal<DentalService[]>([]); readonly dentists = signal<Dentist[]>([]); readonly adminServices = signal<DentalService[]>([]); readonly adminDentists = signal<Dentist[]>([]); readonly editingServiceId=signal(''); readonly editingDentistId=signal(''); readonly history = signal<ClinicalRecord[]>([]); readonly users = signal<Profile[]>([]); readonly blocks=signal<AvailabilityBlock[]>([]); readonly report = signal<{from:string;to:string;completed:number;cancelled:number;pending:number;income:number}|null>(null); readonly recordingId = signal('');
  readonly clinicCurrency=signal('PEN');readonly availableSlots=signal<string[]>([]);readonly availabilityState=signal<'idle'|'loading'|'ready'|'error'>('idle');readonly adminSection=signal<'overview'|'appointments'|'catalog'|'team'|'availability'|'users'|'reports'>('overview');
  readonly rescheduleAvailability=signal<Record<string,RescheduleAvailability>>({});
  private availabilityRequest=0;
  private readonly rescheduleRequests=new Map<string,number>();
  readonly weekDays=[{value:'MONDAY',label:'Lunes'},{value:'TUESDAY',label:'Martes'},{value:'WEDNESDAY',label:'Miércoles'},{value:'THURSDAY',label:'Jueves'},{value:'FRIDAY',label:'Viernes'},{value:'SATURDAY',label:'Sábado'},{value:'SUNDAY',label:'Domingo'}];
  readonly pendingAppointments=computed(()=>this.appointments().filter(item=>item.status==='PENDIENTE').length);
  readonly completedAppointments=computed(()=>this.appointments().filter(item=>item.status==='COMPLETADA').length);
  readonly activePatients=computed(()=>this.users().filter(person=>person.role==='PACIENTE'&&person.active).length);
  readonly form = this.fb.group({ firstName: [''], lastName: [''], email: ['', [Validators.required, Validators.email]], password: ['', [Validators.minLength(8)]], confirmPassword: [''] });
  readonly bookingForm=this.fb.group({serviceId:['',Validators.required],dentistId:['',Validators.required],date:['',Validators.required],slot:['',Validators.required]});
  readonly profileForm=this.fb.group({firstName:['',Validators.required],lastName:['',Validators.required],phone:['',[Validators.maxLength(30),Validators.pattern(/^$|^[+\d\s()-]{7,30}$/)]]});
  readonly serviceForm=this.fb.group({name:['',Validators.required],description:['',Validators.required],approximatePrice:[0,[Validators.required,Validators.min(0)]]});
  readonly dentistForm=this.fb.group({fullName:['',Validators.required],specialty:['',Validators.required],experience:['',Validators.required],schedule:['',Validators.required],workingDays:this.fb.control<string[]>([],Validators.required),startTime:['',Validators.required],endTime:['',Validators.required]});
  readonly selectedDentistPhoto=signal<File|null>(null);readonly dentistPhotoPreview=signal<string|null>(null);
  readonly blockForm=this.fb.group({dentistId:['',Validators.required],startsAt:['',Validators.required],endsAt:['',Validators.required],reason:['']});
  readonly recordForm=this.fb.group({diagnosis:['',Validators.required],treatment:['',Validators.required],observations:[''],prescription:[''],amount:[0,Validators.min(0)]});
  readonly reportForm=this.fb.group({from:['',Validators.required],to:['',Validators.required]});
  ngOnInit():void {this.api.clinic().subscribe({next:clinic=>this.clinicCurrency.set(clinic.currency||'PEN')});this.loadPortalData();}
  private loadPortalData():void {const user=this.auth.user();if(!user)return;const admin=user.role==='ADMINISTRADOR';this.api.appointments(admin).subscribe({next:x=>this.appointments.set(x),error:e=>this.fail(e)});if(admin){this.api.users().subscribe({next:x=>this.users.set(x),error:e=>this.fail(e)});this.api.servicesAdmin().subscribe({next:x=>this.adminServices.set(x),error:e=>this.fail(e)});this.api.dentistsAdmin().subscribe({next:x=>this.adminDentists.set(x),error:e=>this.fail(e)});this.api.blocks().subscribe({next:x=>this.blocks.set(x),error:e=>this.fail(e)});}else{this.api.services().subscribe({next:x=>this.services.set(x),error:e=>this.fail(e)});this.api.dentists().subscribe({next:x=>this.dentists.set(x),error:e=>this.fail(e)});this.api.history().subscribe({next:x=>this.history.set(x),error:e=>this.fail(e)});this.api.profile().subscribe({next:x=>this.profileForm.patchValue(x),error:e=>this.fail(e)});}}
  setMode(mode: 'login'|'register'|'forgot'|'reset'): void { this.mode.set(mode); this.notice.set(''); }
  scrollToSection(event:MouseEvent,id:string):void{event.preventDefault();document.getElementById(id)?.scrollIntoView({behavior:'smooth',block:'start'});}
  logout():void{this.auth.logout();void this.router.navigateByUrl('/');}
  private ok(message:string):void{this.notice.set(message);this.isError.set(false);}
  book():void{if(!this.validateForm(this.bookingForm))return;const value=this.bookingForm.getRawValue();this.api.book({serviceId:value.serviceId!,dentistId:value.dentistId!,startsAt:`${value.date}T${value.slot}`}).subscribe({next:x=>{this.appointments.update(list=>[x,...list]);this.bookingForm.reset();this.availableSlots.set([]);this.availabilityState.set('idle');this.ok('Solicitud enviada. La clínica te confirmará por correo.');},error:e=>this.fail(e)});}
  onDentistChange():void{this.availabilityRequest++;this.bookingForm.controls.date.setValue('');this.bookingForm.controls.slot.setValue('');this.availableSlots.set([]);this.availabilityState.set('idle');}
  loadAvailableSlots():void{const dentistId=this.bookingForm.controls.dentistId.value,date=this.bookingForm.controls.date.value;this.bookingForm.controls.slot.setValue('');this.availableSlots.set([]);if(!dentistId||!date){this.availabilityState.set('idle');return;}const request=++this.availabilityRequest;this.availabilityState.set('loading');this.api.availability(dentistId,date).subscribe({next:result=>{if(request!==this.availabilityRequest)return;this.availableSlots.set(result.slots.map(slot=>slot.slice(0,5)));this.availabilityState.set('ready');},error:()=>{if(request===this.availabilityRequest)this.availabilityState.set('error');}});}
  cancel(id:string):void{this.api.cancelAppointment(id).subscribe({next:x=>this.appointments.update(list=>list.map(a=>a.id===id?x:a)),error:e=>this.fail(e)});}
  reschedule(id:string,startsAt:string,admin=false):void{if(!startsAt){this.ok('Selecciona una fecha y hora.');return;}this.api.rescheduleAppointment(id,startsAt,admin).subscribe({next:x=>{this.appointments.update(list=>list.map(a=>a.id===id?x:a));this.ok('Cita reprogramada.');},error:e=>this.fail(e)});}
  rescheduleState(id:string):RescheduleAvailability{return this.rescheduleAvailability()[id]??{date:'',slots:[],state:'idle'};}
  minRescheduleDate():string{const date=new Date(Date.now()+24*60*60*1000);return date.getFullYear()+'-'+String(date.getMonth()+1).padStart(2,'0')+'-'+String(date.getDate()).padStart(2,'0');}
  loadRescheduleSlots(item:Appointment,date:string):void{
    const request=(this.rescheduleRequests.get(item.id)??0)+1;this.rescheduleRequests.set(item.id,request);
    if(!date){this.rescheduleAvailability.update(state=>({...state,[item.id]:{date:'',slots:[],state:'idle'}}));return;}
    this.rescheduleAvailability.update(state=>({...state,[item.id]:{date,slots:[],state:'loading'}}));
    this.api.availability(item.dentistId,date).subscribe({
      next:result=>{if(this.rescheduleRequests.get(item.id)!==request)return;const cutoff=Date.now()+24*60*60*1000;const slots=result.slots.map(slot=>slot.slice(0,5)).filter(slot=>new Date(date+'T'+slot+':00').getTime()>cutoff);this.rescheduleAvailability.update(state=>({...state,[item.id]:{date,slots,state:'ready'}}));},
      error:()=>{if(this.rescheduleRequests.get(item.id)===request)this.rescheduleAvailability.update(state=>({...state,[item.id]:{date,slots:[],state:'error'}}));}
    });
  }
  reschedulePatient(item:Appointment,date:string,slot:string):void{
    if(!date||!slot){this.failMessage('Selecciona una fecha y un horario disponible.');return;}
    if(new Date(date+'T'+slot+':00').getTime()<=Date.now()+24*60*60*1000){this.failMessage('Elige un horario con más de 24 horas de anticipación.');return;}
    const availability=this.rescheduleState(item.id);
    if(availability.date!==date||!availability.slots.includes(slot)){this.failMessage('Actualiza la fecha para consultar los horarios disponibles.');this.loadRescheduleSlots(item,date);return;}
    this.api.rescheduleAppointment(item.id,date+'T'+slot).subscribe({
      next:updated=>{this.appointments.update(list=>list.map(a=>a.id===item.id?updated:a));this.rescheduleAvailability.update(state=>{const next={...state};delete next[item.id];return next;});this.ok('Cita reprogramada.');},
      error:error=>{if(error.status===409)this.failMessage('Ese horario dejó de estar disponible. Elige otro horario.');else if(error.status===400)this.failMessage('La reprogramación debe hacerse con más de 24 horas de anticipación.');else this.fail(error);}
    });
  }
  setStatus(id:string,status:Appointment['status']):void{this.api.changeAppointment(id,status).subscribe({next:x=>this.appointments.update(list=>list.map(a=>a.id===id?x:a)),error:e=>this.fail(e)});}
  saveProfile():void{if(!this.validateForm(this.profileForm))return;this.api.updateProfile(this.profileForm.getRawValue() as {firstName:string;lastName:string;phone:string}).subscribe({next:()=>this.ok('Tus datos quedaron actualizados.'),error:e=>this.fail(e)});}
  saveService():void{if(!this.validateForm(this.serviceForm))return;const value=this.serviceForm.getRawValue() as {name:string;description:string;approximatePrice:number};const request=this.editingServiceId()?this.api.updateService(this.editingServiceId(),value):this.api.createService(value);request.subscribe({next:()=>{this.serviceForm.reset({approximatePrice:0});this.editingServiceId.set('');this.api.servicesAdmin().subscribe({next:x=>this.adminServices.set(x)});this.ok('Catálogo actualizado.');},error:e=>this.fail(e)});}
  editService(item:DentalService):void{this.editingServiceId.set(item.id);this.serviceForm.patchValue(item);}
  removeService(id:string):void{this.api.deleteService(id).subscribe({next:()=>this.adminServices.update(list=>list.filter(item=>item.id!==id)),error:e=>this.fail(e)});}
  saveDentist():void{
    if(!this.validateForm(this.dentistForm))return;
    const value=this.dentistForm.getRawValue() as {fullName:string;specialty:string;experience:string;schedule:string;workingDays:string[];startTime:string;endTime:string};
    if(value.endTime<=value.startTime){this.dentistForm.controls.endTime.setErrors({range:true});this.dentistForm.controls.endTime.markAsTouched();this.failMessage('La hora de cierre debe ser posterior a la hora de apertura.');return;}
    const request=this.editingDentistId()?this.api.updateDentist(this.editingDentistId(),value):this.api.createDentist(value);
    request.subscribe({next:response=>{
      const dentist=response as Dentist;this.editingDentistId.set(dentist.id);
      const photo=this.selectedDentistPhoto();
      const finish=()=>{this.dentistForm.reset({workingDays:[]});this.editingDentistId.set('');this.selectedDentistPhoto.set(null);this.dentistPhotoPreview.set(null);this.api.dentistsAdmin().subscribe({next:x=>this.adminDentists.set(x)});this.ok('Perfil del odontólogo actualizado.');};
      if(!photo){finish();return;}
      this.api.uploadDentistPhoto(dentist.id,photo).subscribe({next:()=>finish(),error:e=>this.fail(e)});
    },error:e=>this.fail(e)});
  }
  onDentistPhotoSelected(event:Event):void{
    const input=event.target as HTMLInputElement;const file=input.files?.[0];if(!file)return;
    if(!['image/jpeg','image/png'].includes(file.type)){this.failMessage('Selecciona una imagen JPG o PNG.');input.value='';return;}
    if(file.size>5*1024*1024){this.failMessage('La imagen no puede superar 5 MB.');input.value='';return;}
    const current=this.dentistPhotoPreview();if(current?.startsWith('blob:'))URL.revokeObjectURL(current);
    this.selectedDentistPhoto.set(file);this.dentistPhotoPreview.set(URL.createObjectURL(file));
  }
  isWorkingDaySelected(day:string):boolean{return this.dentistForm.controls.workingDays.value?.includes(day)??false;}
  toggleWorkingDay(day:string):void{const control=this.dentistForm.controls.workingDays;const selected=control.value??[];control.setValue(selected.includes(day)?selected.filter(value=>value!==day):[...selected,day]);control.markAsTouched();control.markAsDirty();}
  editDentist(item:Dentist):void{this.editingDentistId.set(item.id);this.dentistForm.patchValue({fullName:item.fullName,specialty:item.specialty,experience:item.experience,schedule:item.schedule,workingDays:item.workingDays,startTime:item.startTime.slice(0,5),endTime:item.endTime.slice(0,5)});}
  formatAppointmentDateTime(value:string|null|undefined):string{if(!value)return 'Hora no disponible';const match=value.match(/^([0-9]{4})-([0-9]{2})-([0-9]{2})[T ]([0-9]{2}):([0-9]{2})/);return match?match[3]+'/'+match[2]+'/'+match[1]+' · '+match[4]+':'+match[5]:value;}
  formatClockTime(value:string|null|undefined):string{return value?value.slice(0,5):'—';}
  dentistWorkingDays(dentist:Dentist):string{return this.weekDays.filter(day=>dentist.workingDays?.includes(day.value)).map(day=>day.label).join(', ')||'Sin días configurados';}
  uploadDentistPhoto(event:Event,id:string):void{const input=event.target as HTMLInputElement;const file=input.files?.[0];if(!file)return;if(!['image/jpeg','image/png'].includes(file.type)){this.failMessage('Selecciona una imagen JPG o PNG.');input.value='';return;}if(file.size>5*1024*1024){this.failMessage('La imagen no puede superar 5 MB.');input.value='';return;}this.api.uploadDentistPhoto(id,file).subscribe({next:updated=>{this.adminDentists.update(list=>list.map(item=>item.id===updated.id?updated:item));this.ok('Foto del odontólogo actualizada.');input.value='';},error:e=>this.fail(e)});}
  removeDentist(id:string):void{this.api.deleteDentist(id).subscribe({next:()=>this.adminDentists.update(list=>list.filter(item=>item.id!==id)),error:e=>this.fail(e)});}
  startRecord(id:string):void{this.recordingId.set(id);this.recordForm.reset({amount:0});}
  saveRecord():void{if(!this.recordingId()||!this.validateForm(this.recordForm))return;this.api.createClinicalRecord(this.recordingId(),this.recordForm.getRawValue() as {diagnosis:string;treatment:string;observations:string;prescription:string;amount:number}).subscribe({next:()=>{this.ok('Atención guardada en el historial clínico.');this.recordingId.set('');this.api.appointments(true).subscribe({next:x=>this.appointments.set(x)});},error:e=>this.fail(e)});}
  createBlock():void{if(!this.validateForm(this.blockForm))return;const value=this.blockForm.getRawValue();if(value.endsAt!<=value.startsAt!){this.blockForm.controls.endsAt.setErrors({range:true});this.blockForm.controls.endsAt.markAsTouched();this.failMessage('El final del bloqueo debe ser posterior al inicio.');return;}this.api.createBlock({dentistId:value.dentistId!,startsAt:value.startsAt!,endsAt:value.endsAt!,reason:value.reason??''}).subscribe({next:block=>{this.blocks.update(items=>[...items,block].sort((a,b)=>a.startsAt.localeCompare(b.startsAt)));this.blockForm.reset();this.ok('Bloqueo añadido. Esos horarios ya no aparecerán disponibles.');},error:e=>this.fail(e)});}
  deleteBlock(id:string):void{this.api.deleteBlock(id).subscribe({next:()=>{this.blocks.update(items=>items.filter(item=>item.id!==id));this.ok('Bloqueo retirado.');},error:e=>this.fail(e)});}
  toggleUser(person:Profile):void{this.api.updateUserActive(person.id,!person.active).subscribe({next:x=>this.users.update(list=>list.map(u=>u.id===x.id?x:u)),error:e=>this.fail(e)});}
  loadReport():void{if(!this.validateForm(this.reportForm))return;const {from,to}=this.reportForm.getRawValue();if(from!>to!){this.reportForm.controls.to.setErrors({range:true});this.reportForm.controls.to.markAsTouched();this.failMessage('La fecha final debe ser igual o posterior a la inicial.');return;}this.api.report(from!,to!).subscribe({next:x=>this.report.set(x),error:e=>this.fail(e)});}
  downloadPrescription(id:string):void{this.api.prescription(id).subscribe({next:blob=>{const url=URL.createObjectURL(blob);const link=document.createElement('a');link.href=url;link.download=`receta-${id}.pdf`;link.click();URL.revokeObjectURL(url);},error:e=>this.fail(e)});}
  private fail(error: {error?:{detail?:string;message?:string;title?:string}|string}):void{const body=typeof error.error==='string'?error.error:error.error?.detail??error.error?.message??error.error?.title;this.isError.set(true);this.notice.set(body??'No pudimos completar la acción. Intenta de nuevo.');}
  private failMessage(message:string):void{this.isError.set(true);this.notice.set(message);}
  private validateForm(form:AbstractControl):boolean{if(form.valid)return true;form.markAllAsTouched();this.failMessage('Revisa los campos marcados e inténtalo de nuevo.');return false;}
  controlError(form:AbstractControl,name:string):string{const control=form.get(name);if(!control||!control.errors||(!control.touched&&!control.dirty))return '';if(control.hasError('required'))return 'Este campo es obligatorio.';if(control.hasError('min'))return 'El valor debe ser cero o mayor.';if(control.hasError('maxlength'))return 'El valor supera el máximo permitido.';if(control.hasError('minlength'))return 'El valor no alcanza la longitud mínima.';if(control.hasError('pattern'))return 'Ingresa un formato válido.';if(control.hasError('range'))return 'La fecha u hora final debe ser posterior.';return 'Revisa este valor.';}
  authFieldError(name:'firstName'|'lastName'|'email'|'password'|'confirmPassword'):string{if(!this.isError())return '';const value=this.form.controls[name].value??'';if(name==='email'&&this.form.controls.email.invalid)return this.form.controls.email.hasError('required')?'Ingresa tu correo.':'Ingresa un correo válido.';if((name==='firstName'||name==='lastName')&&this.mode()==='register'&&!value.trim())return 'Este campo es obligatorio.';if(name==='password'&&['login','register','reset'].includes(this.mode())&&(!value||this.form.controls.password.hasError('minlength')))return 'La contraseña debe tener al menos 8 caracteres.';if(name==='confirmPassword'&&this.mode()==='reset'&&(!value||value!==this.form.controls.password.value))return value?'Las contraseñas no coinciden.':'Confirma la contraseña.';return '';}
  submit(): void {
    this.notice.set(''); this.isError.set(false);
    const mode=this.mode();
    const invalid=this.form.controls.email.invalid || ((mode==='login'||mode==='register'||mode==='reset')&&(!this.form.controls.password.value||this.form.controls.password.invalid)) || (mode==='register'&&(!this.form.controls.firstName.value?.trim()||!this.form.controls.lastName.value?.trim())) || (mode==='reset'&&(!this.form.controls.confirmPassword.value||this.form.controls.password.value!==this.form.controls.confirmPassword.value));
    if (invalid) {this.form.markAllAsTouched();this.isError.set(true);this.notice.set('Revisa los campos marcados e inténtalo de nuevo.');return;}
    const value = this.form.getRawValue(); this.busy.set(true);
    const done = () => this.busy.set(false);
    if (this.mode() === 'login') this.api.login({ email: value.email!, password: value.password! }).subscribe({ next: result => { this.auth.save(result); void this.router.navigateByUrl('/'); }, error: err => { this.isError.set(true); this.notice.set(err.error?.detail ?? 'No pudimos iniciar sesión. Revisa tus datos.'); done(); } });
    else if (this.mode() === 'register') this.api.register({ firstName: value.firstName!, lastName: value.lastName!, email: value.email!, password: value.password! }).subscribe({ next: result => { this.auth.save(result); void this.router.navigateByUrl('/'); }, error: err => { this.isError.set(true); this.notice.set(err.error?.detail ?? 'No pudimos crear tu cuenta.'); done(); } });
    else if (this.mode() === 'forgot') this.api.forgotPassword(value.email!).subscribe({ next: result => { this.notice.set(result.message); done(); }, error: () => { this.isError.set(true); this.notice.set('No pudimos procesar la solicitud. Intenta de nuevo.'); done(); } });
    else if (this.mode() === 'reset') {
      if (value.password !== value.confirmPassword) { this.isError.set(true); this.notice.set('Las contraseñas no coinciden.'); done(); return; }
      const token = new URLSearchParams(location.search).get('token') ?? '';
      this.api.resetPassword(token, value.password!).subscribe({ next: () => { this.setMode('login'); this.notice.set('Contraseña actualizada. Ya puedes iniciar sesión.'); done(); }, error: err => { this.isError.set(true); this.notice.set(err.error?.detail ?? 'El enlace venció o no es válido.'); done(); } });
    }
  }
}
