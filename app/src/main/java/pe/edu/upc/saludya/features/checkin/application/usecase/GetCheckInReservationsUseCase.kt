package pe.edu.upc.saludya.features.checkin.application.usecase

import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

import pe.edu.upc.saludya.features.checkin.domain.model.AppointmentStatus
import pe.edu.upc.saludya.features.checkin.domain.model.Reservation
import pe.edu.upc.saludya.features.checkin.domain.repositories.CheckInRepository

/**
 * Historia "Código QR": lista las reservas vigentes y, si la atención de hoy ya
 * terminó, conserva la cita en estado ATTENDED para consultar el ticket y la cola.
 */
class GetCheckInReservationsUseCase @Inject constructor(
    private val repository: CheckInRepository,
) {
    suspend operator fun invoke(): List<Reservation> {
        val today = LocalDate.now(ZoneId.of("America/Lima"))
        return repository.getReservations().filter {
            it.canCheckIn || (it.status == AppointmentStatus.ATTENDED && it.date == today)
        }
    }
}