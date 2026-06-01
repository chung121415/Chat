package com.example.webthoitrang.Service;
import com.example.webthoitrang.Entity.Staff;
import com.example.webthoitrang.Repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StaffService {
    @Autowired
    private StaffRepository staffRepository;

    public List<Staff> getAll() {
        return staffRepository.findAllStaffOnly(); 
    }

    public Staff getById(Integer id) {
        return staffRepository.findById(id).orElse(null);
    }

    public Staff save(Staff staff) {
        return staffRepository.save(staff);
    }

    public void delete(Integer id) {
        staffRepository.deleteById(id);
    }
}