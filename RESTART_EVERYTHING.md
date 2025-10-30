# 🚀 Complete Restart Guide - PumpFiction

## ⚠️ IMPORTANT: You MUST restart all services for CORS to work!

The CORS configuration has been added to all backend services, but **services must be restarted** for changes to take effect.

---

## 📋 Step-by-Step Instructions

### Step 1: Stop All Running Services

**In each terminal running a service, press `Ctrl+C` to stop it:**
- Terminal with auth-service
- Terminal with user-service
- Terminal with workout-service
- Terminal with frontend (npm run dev)

**Or kill all at once (PowerShell):**
```powershell
taskkill /F /IM java.exe
taskkill /F /IM node.exe
```

---

### Step 2: Start Backend Services (One by One)

#### Terminal 1 - Auth Service (Port 8081)
```powershell
cd d:\Personal_Projects\PumpFiction\PumpFiction\auth-service
.\mvnw.cmd spring-boot:run
```
**✅ Wait for:** `Started AuthServiceApplication in X seconds`

#### Terminal 2 - User Service (Port 8082)
```powershell
cd d:\Personal_Projects\PumpFiction\PumpFiction\user-service
.\mvnw.cmd spring-boot:run
```
**✅ Wait for:** `Started UserServiceApplication in X seconds`

#### Terminal 3 - Workout Service (Port 8083)
```powershell
cd d:\Personal_Projects\PumpFiction\PumpFiction\workout-service
.\mvnw.cmd spring-boot:run
```
**✅ Wait for:** `Started WorkoutServiceApplication in X seconds`

---

### Step 3: Start Frontend

#### Terminal 4 - Frontend (Port 3000)

**Option A - Using Batch File (Recommended):**
```powershell
cd d:\Personal_Projects\PumpFiction\PumpFiction
.\START_FRONTEND.bat
```

**Option B - Manual:**
```powershell
cd d:\Personal_Projects\PumpFiction\PumpFiction\frontend
npm run dev
```

**✅ Wait for:**
```
✓ Ready in X.Xs
○ Compiling / ...
✓ Compiled / in X.Xs
```

**📱 Open your browser to:** `http://localhost:3000` (or the port shown)

---

## 🧪 Verify CORS is Working

After restarting **auth-service**, when you try to register, you should see these logs:

### ✅ CORRECT (CORS Working):
```
DEBUG --- Securing OPTIONS /auth/register
DEBUG --- Securing POST /auth/register
INFO  --- User registered successfully
```

### ❌ WRONG (CORS Not Working):
```
DEBUG --- Securing OPTIONS /auth/register
DEBUG --- Securing OPTIONS /auth/register  (repeating)
```

If you only see OPTIONS requests repeating, the service **hasn't been restarted** yet!

---

## 🎯 Test Registration

1. Open `http://localhost:3000`
2. Click **"Get Started"**
3. Fill in the form:
   - Email: test@example.com
   - Password: Test123!
   - Name: Test User
   - Age: 25
   - Gender: MALE
   - Height: 175
   - Weight: 75
4. Click **"Create Account"**
5. Should redirect to **Dashboard** ✅

---

## 🔍 Troubleshooting

### Issue: "CORS policy" error in browser console
**Solution:** Backend service wasn't restarted. Stop and restart it.

### Issue: Frontend shows "localhost:54112" instead of "localhost:3000"
**Solution:**
```powershell
cd frontend
Remove-Item -Recurse -Force .next
npm run dev
```

### Issue: Backend won't start
**Solution:** Port might be in use:
```powershell
netstat -ano | findstr :8081
netstat -ano | findstr :8082
netstat -ano | findstr :8083
```
Kill the process using the port.

### Issue: "Cannot find module" error
**Solution:**
```powershell
cd frontend
npm install
```

---

## ✅ Success Checklist

- [ ] Stopped all services (Ctrl+C or taskkill)
- [ ] Started auth-service (port 8081)
- [ ] Started user-service (port 8082)
- [ ] Started workout-service (port 8083)
- [ ] Started frontend (port 3000)
- [ ] Opened http://localhost:3000 in browser
- [ ] Clicked "Get Started" and saw registration form
- [ ] Successfully registered a new account
- [ ] Redirected to dashboard after registration

---

## 📞 Still Having Issues?

Check the logs for each service:
- Look for "CORS" or "CorsConfiguration" in the startup logs
- Should see: `Mapped [/**] onto CorsConfiguration`

If you don't see this, the service didn't load the new configuration.

---

**Good luck! 🎉**
