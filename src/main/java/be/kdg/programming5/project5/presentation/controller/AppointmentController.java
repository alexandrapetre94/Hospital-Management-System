package be.kdg.programming5.project5.presentation.controller;

import be.kdg.programming5.project5.domain.Appointment;
import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.service.interfaces.AppointmentServiceInterface;
import be.kdg.programming5.project5.service.interfaces.DoctorServiceInterface;
import be.kdg.programming5.project5.service.interfaces.PatientServiceInterface;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentServiceInterface appointmentService;
    private final DoctorServiceInterface doctorService;
    private final PatientServiceInterface patientService;

    public AppointmentController(AppointmentServiceInterface appointmentService,
                                 DoctorServiceInterface doctorService,
                                 PatientServiceInterface patientService) {
        this.appointmentService = appointmentService;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    @GetMapping
    public String showAppointments(Model model) {
        List<Appointment> appointments = appointmentService.getAllAppointments();
        model.addAttribute("appointments", appointments);
        return "appointment/appointments";
    }

    @GetMapping("/{id}")
    public String showAppointmentDetails(@PathVariable("id") int id, Model model) {
        var optAppt = appointmentService.getAppointmentById(id);
        if (optAppt.isEmpty()) {
            return "redirect:/appointment";
        }
        Appointment appt = optAppt.get();

        Doctor doctor = doctorService.getDoctorById(appt.getDoctorId());
        Patient patient = patientService.getPatientById(appt.getPatientId());

        model.addAttribute("appointment", appt);
        model.addAttribute("doctor", doctor);
        model.addAttribute("patient", patient);

        return "appointment/details-appointment";
    }

    @PostMapping("/{id}/delete")
    public String deleteAppointment(@PathVariable("id") int id) {
        appointmentService.deleteAppointment(id);
        return "redirect:/appointment";
    }

    @GetMapping("/add")
    public String showAddAppointmentForm(Model model) {
        Appointment empty = new Appointment(0, LocalDate.now(), 0.0, 0, 0);
        model.addAttribute("appointment", empty);
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("patients", patientService.getAllPatients());
        return "appointment/add-appointment";
    }

    @PostMapping("/add")
    public String addAppointmentSubmit(@ModelAttribute("appointment") Appointment appointment) {
        System.out.println("Adding appointment: " + appointment);
        appointmentService.addAppointment(appointment);
        return "redirect:/appointment";
    }
}
