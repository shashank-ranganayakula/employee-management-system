# Test Employee Management API

Write-Host "Testing Employee Management System API" -ForegroundColor Green
Write-Host "=======================================" -ForegroundColor Green
Write-Host ""

# Test 1: Login
Write-Host "1. Testing Login..." -ForegroundColor Yellow
try {
    $loginBody = @{
        username = "admin"
        password = "admin"
    } | ConvertTo-Json

    $loginResponse = Invoke-RestMethod -Uri 'http://localhost:8080/auth/login' `
        -Method Post `
        -Body $loginBody `
        -ContentType 'application/json'
    
    $token = $loginResponse.token
    Write-Host "✓ Login successful! Token received." -ForegroundColor Green
    Write-Host "Token: $($token.Substring(0, 20))..." -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "✗ Login failed: $_" -ForegroundColor Red
    exit 1
}

# Test 2: Get all departments
Write-Host "2. Testing Get All Departments..." -ForegroundColor Yellow
try {
    $headers = @{
        Authorization = "Bearer $token"
    }
    
    $departments = Invoke-RestMethod -Uri 'http://localhost:8080/api/departments' `
        -Method Get `
        -Headers $headers
    
    Write-Host "✓ Retrieved $($departments.Count) departments" -ForegroundColor Green
    $departments | ForEach-Object { Write-Host "  - $($_.name): $($_.description)" -ForegroundColor Gray }
    Write-Host ""
} catch {
    Write-Host "✗ Get departments failed: $_" -ForegroundColor Red
}

# Test 3: Get all employees
Write-Host "3. Testing Get All Employees..." -ForegroundColor Yellow
try {
    $employees = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' `
        -Method Get `
        -Headers $headers
    
    Write-Host "✓ Retrieved $($employees.Count) employees" -ForegroundColor Green
    $employees | ForEach-Object { 
        Write-Host "  - $($_.name) ($($_.email)) - Dept: $($_.department.name)" -ForegroundColor Gray 
    }
    Write-Host ""
} catch {
    Write-Host "✗ Get employees failed: $_" -ForegroundColor Red
}

# Test 4: Create new department
Write-Host "4. Testing Create Department..." -ForegroundColor Yellow
try {
    $newDept = @{
        name = "Marketing"
        description = "Marketing and communications team"
    } | ConvertTo-Json
    
    $createdDept = Invoke-RestMethod -Uri 'http://localhost:8080/api/departments' `
        -Method Post `
        -Headers $headers `
        -Body $newDept `
        -ContentType 'application/json'
    
    Write-Host "✓ Created department: $($createdDept.name) (ID: $($createdDept.id))" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Create department failed: $_" -ForegroundColor Red
}

# Test 5: Create new employee
Write-Host "5. Testing Create Employee..." -ForegroundColor Yellow
try {
    $newEmployee = @{
        name = "Alice Brown"
        email = "alice.brown@example.com"
        department = @{
            id = 1
        }
    } | ConvertTo-Json
    
    $createdEmployee = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' `
        -Method Post `
        -Headers $headers `
        -Body $newEmployee `
        -ContentType 'application/json'
    
    Write-Host "✓ Created employee: $($createdEmployee.name) (ID: $($createdEmployee.id))" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Create employee failed: $_" -ForegroundColor Red
}

# Test 6: Update employee
Write-Host "6. Testing Update Employee..." -ForegroundColor Yellow
try {
    $updateEmployee = @{
        name = "John Doe Updated"
        email = "john.doe.updated@example.com"
        department = @{
            id = 2
        }
    } | ConvertTo-Json
    
    $updatedEmployee = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees/1' `
        -Method Put `
        -Headers $headers `
        -Body $updateEmployee `
        -ContentType 'application/json'
    
    Write-Host "✓ Updated employee: $($updatedEmployee.name)" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Update employee failed: $_" -ForegroundColor Red
}

# Test 7: Get single employee
Write-Host "7. Testing Get Single Employee..." -ForegroundColor Yellow
try {
    $employee = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees/1' `
        -Method Get `
        -Headers $headers
    
    Write-Host "✓ Retrieved employee: $($employee.name) - $($employee.email)" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Get employee failed: $_" -ForegroundColor Red
}

Write-Host "=======================================" -ForegroundColor Green
Write-Host "API Testing Complete!" -ForegroundColor Green
Write-Host ""
Write-Host "Access Swagger UI at: http://localhost:8080/swagger" -ForegroundColor Cyan
Write-Host "Access H2 Console at: http://localhost:8080/h2-console" -ForegroundColor Cyan
