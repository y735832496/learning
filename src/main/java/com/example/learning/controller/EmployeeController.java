package com.example.learning.controller;

import com.example.learning.entity.Employee;
import com.example.learning.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "员工管理", description = "员工信息的增删改查API")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/{userId}")
    @Operation(summary = "根据ID查询员工", description = "根据员工ID获取单个员工的详细信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                    content = @Content(schema = @Schema(implementation = Employee.class))),
            @ApiResponse(responseCode = "404", description = "员工不存在")
    })
    public ResponseEntity<Employee> getEmployeeById(
            @Parameter(description = "员工ID", required = true, example = "1001")
            @PathVariable Integer userId) {
        Employee employee = employeeService.getEmployeeById(userId);
        return employee != null ? ResponseEntity.ok(employee) : ResponseEntity.notFound().build();
    }

    @GetMapping
    @Operation(summary = "查询所有员工", description = "获取系统中所有员工的列表信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                    content = @Content(schema = @Schema(implementation = Employee.class)))
    })
    public ResponseEntity<List<Employee>> getAllEmployees() throws Exception {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/level/{level}")
    @Operation(summary = "根据级别查询员工", description = "根据员工级别查询所有符合条件的员工")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                    content = @Content(schema = @Schema(implementation = Employee.class)))
    })
    public ResponseEntity<List<Employee>> getEmployeesByLevel(
            @Parameter(description = "员工级别", required = true, example = "3")
            @PathVariable Byte level) {
        return ResponseEntity.ok(employeeService.getEmployeesByLevel(level));
    }

    @GetMapping("/active")
    @Operation(summary = "查询在职员工", description = "获取所有在职状态的员工列表")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                    content = @Content(schema = @Schema(implementation = Employee.class)))
    })
    public ResponseEntity<List<Employee>> getActiveEmployees() {
        return ResponseEntity.ok(employeeService.getActiveEmployees());
    }

    @GetMapping("/search")
    @Operation(summary = "条件搜索员工", description = "根据姓氏、在职状态、级别等条件搜索员工")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                    content = @Content(schema = @Schema(implementation = Employee.class)))
    })
    public ResponseEntity<List<Employee>> searchEmployees(
            @Parameter(description = "员工姓氏", example = "张")
            @RequestParam(required = false) String lastName,
            @Parameter(description = "在职状态", example = "true")
            @RequestParam(required = false) Boolean isActive,
            @Parameter(description = "员工级别", example = "3")
            @RequestParam(required = false) Byte level) {
        Employee condition = new Employee();
        condition.setLastName(lastName);
        condition.setIsActive(isActive);
        condition.setLevel(level);
        return ResponseEntity.ok(employeeService.getEmployeesByCondition(condition));
    }

    @PostMapping
    @Operation(summary = "新增员工", description = "添加新的员工信息到系统中")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "新增成功", 
                    content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "400", description = "请求参数错误")
    })
    public ResponseEntity<Boolean> addEmployee(
            @Parameter(description = "员工信息", required = true)
            @RequestBody Employee employee) {
        return ResponseEntity.ok(employeeService.addEmployee(employee));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "更新员工信息", description = "根据员工ID更新员工信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "更新成功", 
                    content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "404", description = "员工不存在")
    })
    public ResponseEntity<Boolean> updateEmployee(
            @Parameter(description = "员工ID", required = true, example = "1001")
            @PathVariable Integer userId,
            @Parameter(description = "更新的员工信息", required = true)
            @RequestBody Employee employee) {
        employee.setUserId(userId);
        return ResponseEntity.ok(employeeService.updateEmployee(employee));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "删除员工", description = "根据员工ID删除员工信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "删除成功", 
                    content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "404", description = "员工不存在")
    })
    public ResponseEntity<Boolean> deleteEmployee(
            @Parameter(description = "员工ID", required = true, example = "1001")
            @PathVariable Integer userId) {
        return ResponseEntity.ok(employeeService.deleteEmployee(userId));
    }

    @GetMapping("/sync")
    @Operation(summary = "同步员工数据", description = "从JSON文件同步员工数据到数据库")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "同步成功", 
                    content = @Content(schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "500", description = "同步失败")
    })
    public ResponseEntity<Boolean> syncEmployee(){
        boolean result = employeeService.syncEmployee();
        return ResponseEntity.ok(result);
    }
}
