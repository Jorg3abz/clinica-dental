export interface Patient { id: string; firstName: string; lastName: string; email: string; role: string; }
export interface AuthResponse { token: string; user: Patient; }
export interface DentalService { id: string; name: string; description: string; approximatePrice: number; }
export interface Dentist { id: string; fullName: string; specialty: string; experience: string; schedule: string; workingDays: string[]; startTime: string; endTime: string; active?: boolean; photoUrl?: string | null; }
export interface Appointment { id: string; serviceId: string; serviceName: string; dentistId: string; dentistName: string; patientName: string; patientEmail: string; startsAt: string; status: 'PENDIENTE'|'CONFIRMADA'|'COMPLETADA'|'CANCELADA'; notes?: string; }
export interface ClinicalRecord { id: string; appointmentId: string; startsAt: string; service: string; dentist: string; diagnosis: string; treatment: string; observations?: string; prescription?: string; amount: number; }
export interface Profile { id: string; firstName: string; lastName: string; email: string; phone?: string; active: boolean; role: string; }
export interface ClinicInfo { name: string; address: string; phone: string; email: string; hours: string; currency: string; }
export interface Availability { dentistId: string; date: string; slots: string[]; }
export interface AvailabilityBlock { id: string; dentistId: string; dentistName: string; startsAt: string; endsAt: string; reason?: string; }
