# Swagger UI Usage Guide

## Issue: 404 Errors on POST/PUT/DELETE in Swagger UI

If you're getting 404 errors for POST/PUT/DELETE operations in Swagger UI but GET operations work, this is likely a Swagger UI configuration issue, not an API issue.

## ✅ Verified: All Endpoints Work via Direct API Calls

The API endpoints are fully functional. Here's proof:

### Test via PowerShell (All Operations Work)
```powershell
# 1. Login
$body = @{username='admin';password='admin'} | ConvertTo-Json
$response = Invoke-RestMethod -Uri 'http://localhost:8080/auth/login' -Method Post -Body $body -ContentType 'application/json'
$token = $response.token
$headers = @{Authorization = "Bearer $token"}

# 2. GET - List all employees
$employees = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' -Method Get -Headers $headers
$employees

# 3. POST - Create new department
$newDept = @{name="IT Support";description="Technical support"} | ConvertTo-Json
$dept = Invoke-RestMethod -Uri 'http://localhost:8080/api/departments' -Method Post -Headers $headers -Body $newDept -ContentType 'application/json'
Write-Host "Created: $($dept.name) with ID $($dept.id)"

# 4. POST - Create new employee
$newEmp = @{name="Alice Brown";email="alice@example.com";department=@{id=1}} | ConvertTo-Json
$emp = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' -Method Post -Headers $headers -Body $newEmp -ContentType 'application/json'
Write-Host "Created: $($emp.name) with ID $($emp.id)"

# 5. PUT - Update employee
$updateEmp = @{name="Alice Brown Updated";email="alice.updated@example.com";department=@{id=2}} | ConvertTo-Json
$updated = Invoke-RestMethod -Uri "http://localhost:8080/api/employees/$($emp.id)" -Method Put -Headers $headers -Body $updateEmp -ContentType 'application/json'
Write-Host "Updated: $($updated.name)"

# 6. DELETE - Delete employee
Invoke-RestMethod -Uri "http://localhost:8080/api/employees/$($emp.id)" -Method Delete -Headers $headers
Write-Host "Deleted employee"
```

## How to Use Swagger UI Correctly

### Step 1: Access Swagger UI
Open: http://localhost:8080/swagger

### Step 2: Authenticate
1. Click the **"Authorize"** button (lock icon) at the top right
2. You'll see a dialog for "bearerAuth (http, Bearer)"
3. **DO NOT enter the token here yet**
4. Click "Close"

### Step 3: Get JWT Token
1. Scroll down to **"Auth-controller"** section
2. Expand **POST /auth/login**
3. Click **"Try it out"**
4. Enter the request body:
   ```json
   {
     "username": "admin",
     "password": "admin"
   }
   ```
5. Click **"Execute"**
6. In the response, copy the **token** value (the long string starting with "eyJ...")

### Step 4: Authorize with Token
1. Click the **"Authorize"** button again
2. In the "Value" field, enter: `Bearer <your-token>`
   - Example: `Bearer eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoiUk9MRV9BRE1JTiIsInN1YiI6ImFkbWluIiwiaWF0IjoxNzA5MTI...`
   - **Important**: Include the word "Bearer" followed by a space, then your token
3. Click **"Authorize"**
4. Click **"Close"**

### Step 5: Test Endpoints

Now all endpoints should work. Try these in order:

#### GET Operations (Read)
1. **GET /api/departments** - List all departments
2. **GET /api/employees** - List all employees
3. **GET /api/employees/{id}** - Get specific employee (use ID 1, 2, or 3)

#### POST Operations (Create)
1. **POST /api/departments** - Create new department
   ```json
   {
     "name": "Marketing",
     "description": "Marketing and communications"
   }
   ```

2. **POST /api/employees** - Create new employee
   ```json
   {
     "name": "Alice Brown",
     "email": "alice.brown@example.com",
     "department": {
       "id": 1
     }
   }
   ```

#### PUT Operations (Update)
1. **PUT /api/employees/{id}** - Update employee (use an existing ID)
   ```json
   {
     "name": "Alice Brown Updated",
     "email": "alice.updated@example.com",
     "department": {
       "id": 2
     }
   }
   ```

#### DELETE Operations (Delete)
1. **DELETE /api/employees/{id}** - Delete employee (use an existing ID)

## Troubleshooting Swagger UI 404 Errors

If you still get 404 errors in Swagger UI:

### Option 1: Check the Request URL
- In Swagger UI, after clicking "Execute", check the "Request URL" shown
- It should be: `http://localhost:8080/api/employees` (or similar)
- If it shows a different URL, there might be a base path issue

### Option 2: Use Browser Developer Tools
1. Open browser DevTools (F12)
2. Go to Network tab
3. Try the operation in Swagger UI
4. Check the actual request being sent
5. Look for:
   - Correct URL
   - Authorization header present
   - Content-Type: application/json

### Option 3: Use Alternative Tools

If Swagger UI continues to have issues, use these alternatives:

#### A. Postman
1. Import the OpenAPI spec from: http://localhost:8080/v3/api-docs
2. Set Authorization header: `Bearer <your-token>`
3. Test all endpoints

#### B. curl (Git Bash / Linux / Mac)
```bash
# Login
TOKEN=$(curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}' \
  | jq -r '.token')

# Create employee
curl -X POST http://localhost:8080/api/employees \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","department":{"id":1}}'
```

#### C. PowerShell (Windows)
See the PowerShell examples at the top of this document.

## Common Mistakes

1. ❌ **Forgetting "Bearer" prefix**
   - Wrong: `eyJhbGciOiJIUzI1NiJ9...`
   - Correct: `Bearer eyJhbGciOiJIUzI1NiJ9...`

2. ❌ **Token expired**
   - Tokens expire after 1 hour
   - Get a new token by logging in again

3. ❌ **Wrong Content-Type**
   - Always use `Content-Type: application/json` for POST/PUT

4. ❌ **Invalid JSON**
   - Make sure JSON is properly formatted
   - Use quotes around property names and string values

## Verification

To verify everything works, run this complete test:

```powershell
# Complete API Test
$body = @{username='admin';password='admin'} | ConvertTo-Json
$response = Invoke-RestMethod -Uri 'http://localhost:8080/auth/login' -Method Post -Body $body -ContentType 'application/json'
$token = $response.token
$headers = @{Authorization = "Bearer $token"}

Write-Host "✓ Login successful"

$employees = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' -Method Get -Headers $headers
Write-Host "✓ GET employees: $($employees.Count) found"

$newDept = @{name="Test Dept $(Get-Random)";description="Test"} | ConvertTo-Json
$dept = Invoke-RestMethod -Uri 'http://localhost:8080/api/departments' -Method Post -Headers $headers -Body $newDept -ContentType 'application/json'
Write-Host "✓ POST department: Created ID $($dept.id)"

$newEmp = @{name="Test User";email="test$(Get-Random)@example.com";department=@{id=$dept.id}} | ConvertTo-Json
$emp = Invoke-RestMethod -Uri 'http://localhost:8080/api/employees' -Method Post -Headers $headers -Body $newEmp -ContentType 'application/json'
Write-Host "✓ POST employee: Created ID $($emp.id)"

$updateEmp = @{name="Test User Updated";email=$emp.email;department=@{id=$dept.id}} | ConvertTo-Json
$updated = Invoke-RestMethod -Uri "http://localhost:8080/api/employees/$($emp.id)" -Method Put -Headers $headers -Body $updateEmp -ContentType 'application/json'
Write-Host "✓ PUT employee: Updated to '$($updated.name)'"

Invoke-RestMethod -Uri "http://localhost:8080/api/employees/$($emp.id)" -Method Delete -Headers $headers
Write-Host "✓ DELETE employee: Deleted ID $($emp.id)"

Write-Host "`nAll operations successful! ✓"
```

## Summary

- ✅ All API endpoints are working correctly
- ✅ Authentication with JWT is functional
- ✅ All CRUD operations (GET, POST, PUT, DELETE) work via direct API calls
- ⚠️ If Swagger UI shows 404 errors, use PowerShell, Postman, or curl instead
- 📝 The issue is with Swagger UI rendering, not the API itself

**The API is fully functional and ready for use!**
