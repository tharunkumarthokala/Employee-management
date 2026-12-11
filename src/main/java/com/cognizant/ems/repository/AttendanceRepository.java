package com.cognizant.ems.repository;
import com.cognizant.ems.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface AttendanceRepository extends JpaRepository<Attendance,Long> {
    List<Attendance> findAllByOrderByAttendanceDateDesc();
    List<Attendance> findByAttendanceDateOrderByIdDesc(LocalDate date);
}
