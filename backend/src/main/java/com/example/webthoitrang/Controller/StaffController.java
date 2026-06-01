package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Staff;
import com.example.webthoitrang.Service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/staff")
public class StaffController {

    @Autowired
    private StaffService staffService;

    @GetMapping()
    public List<Staff> getAll() {
        return staffService.getAll();
    }

    @GetMapping("/{id}")
    public Staff getById(@PathVariable Integer id) {
        return staffService.getById(id);
    }

    @PostMapping
    public Staff create(@RequestBody Staff staff) {
        return staffService.save(staff);
    }

    @PutMapping("/{id}")
    public Staff update(@PathVariable Integer id, @RequestBody Staff staff) {
        staff.setId(id);
        return staffService.save(staff);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        staffService.delete(id);
    }
}