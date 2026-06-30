# 🚀 How to Run Smart Banking System

## Step 1: Make sure you have Java installed!
Open Command Prompt or PowerShell and type:
```bash
java -version
```
You should see something like "java version 1.8" or higher!

## Step 2: Start the Spring Boot Backend
1. Open your IDE (IntelliJ, Eclipse, or VS Code)
2. Open the folder: `c:\Users\sumat\OneDrive\Desktop\smartbank`
3. Find this file:
   ```
   src/main/java/com/smartbank/app/SmartBankApplication.java
   ```
4. Right-click on this file and select **Run**!
5. Wait for the console to show:
   ```
   Started SmartBankApplication in X.XXX seconds
   ```

## Step 3: Open in Chrome!
Once it's running, click this link:
```
http://localhost:8080
```

## Demo Login Credentials
- Admin: `admin` / `admin123`
- Customer: `aarav` / `pass123`

---

## If you're using VS Code:
1. Install the "Spring Boot Extension Pack" from the VS Code Marketplace
2. Open the smartbank folder
3. Open `SmartBankApplication.java`
4. Click the "Run" button that appears above the `main` method!

---

## If you prefer to use command line:
If you have Maven installed, open a terminal in the smartbank folder and run:
```bash
mvn spring-boot:run
```
