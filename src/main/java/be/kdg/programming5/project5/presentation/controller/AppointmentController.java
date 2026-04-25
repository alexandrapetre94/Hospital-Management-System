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

        model.addAttribute("appointment", appt);
        model.addAttribute("doctor", appt.getDoctor());
        model.addAttribute("patient", appt.getPatient());

        return "appointment/details-appointment";
    }

    @PostMapping("/{id}/delete")
    public String deleteAppointment(@PathVariable("id") int id) {
        appointmentService.deleteAppointment(id);
        return "redirect:/appointment";
    }

    @GetMapping("/add")
    public String showAddAppointmentForm(Model model) {
        Appointment empty = new Appointment();
        empty.setDate(LocalDate.now());
        empty.setCost(0.0);

        model.addAttribute("appointment", empty);
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("patients", patientService.getAllPatients());
        return "appointment/add-appointment";
    }

    @PostMapping("/add")
    public String addAppointmentSubmit(@ModelAttribute("appointment") Appointment appointment,
                                       @RequestParam("doctorId") Integer doctorId,
                                       @RequestParam("patientId") Integer patientId) {

        Doctor doctor = doctorService.getDoctorById(doctorId);
        Patient patient = patientService.getPatientById(patientId);

        appointment.setDoctor(doctor);
        appointment.setPatient(patient);

        appointmentService.addAppointment(appointment);
        return "redirect:/appointment";
    }
}