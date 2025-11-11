# BFHL Webhook Challenge - Spring Boot Application

## 📋 Project Overview

This Spring Boot application is designed to complete the *Bajaj Finserv Health Webhook Challenge* for the JAVA track. The application automatically:

1. *Generates a webhook* by sending your registration details to the BFHL API
2. *Receives authentication token* and webhook URL from the response
3. *Determines the SQL question* based on registration number (odd/even)
4. *Submits the SQL solution* using JWT authentication

---

## 🎯 Challenge Requirements Met

✅ *On Startup Execution*: Uses CommandLineRunner - no manual triggers needed  
✅ *POST Request*: Sends registration details to generate webhook  
✅ *JWT Authentication*: Uses Authorization header with access token  
✅ *Question Logic*: Automatically selects SQL query based on regNo (odd → Q1, even → Q2)  
✅ *RestTemplate*: Uses Spring's RestTemplate for HTTP communication  
✅ *No Controllers*: All logic executed via CommandLineRunner  

---

## 📁 Project Structure


webhook-challenge/
├── pom.xml                                    # Maven configuration
├── README.md                                  # This file
├── src/
│   └── main/
│       ├── java/
│       │   └── com/bfhl/webhook/
│       │       ├── WebhookChallengeApplication.java    # Main application
│       │       ├── model/
│       │       │   ├── WebhookRequest.java            # Request model
│       │       │   ├── WebhookResponse.java           # Response model
│       │       │   └── SolutionRequest.java           # Solution model
│       │       └── runner/
│       │           └── WebhookRunner.java             # Core logic
│       └── resources/
│           └── application.properties         # Configuration
└── target/
    └── webhook-challenge.jar                  # Generated JAR file


---

## 🛠 Prerequisites

- *Java 17* or higher ([Download](https://www.oracle.com/java/technologies/downloads/))
- *Maven 3.6+* ([Download](https://maven.apache.org/download.cgi))
- Internet connection (to call BFHL APIs)

### Verify Installation

bash
java -version
# Should show: java version "17.x.x" or higher

mvn -version
# Should show: Apache Maven 3.x.x


---

## 🚀 Setup Instructions

### Step 1: Clone or Download the Project

bash
# If using Git
git clone https://github.com/your-username/webhook-challenge.git
cd webhook-challenge


### Step 2: Update Your Personal Details

Open src/main/java/com/bfhl/webhook/runner/WebhookRunner.java and update:

java
WebhookRequest request = new WebhookRequest(
    "John Doe",              // ⚠ Replace with YOUR name
    "REG12347",              // ⚠ Replace with YOUR registration number
    "john@example.com"       // ⚠ Replace with YOUR email
);


*Important*: 
- Use your actual registration number
- The last 2 digits determine your question (odd = Question 1, even = Question 2)

### Step 3: Build the Project

bash
mvn clean package


This will:
- Download all dependencies
- Compile the code
- Run tests
- Create webhook-challenge.jar in the target/ directory

### Step 4: Run the Application

bash
java -jar target/webhook-challenge.jar


Or using Maven:

bash
mvn spring-boot:run


---

## 📊 SQL Solution Explained

### Question 1 (Odd Registration Numbers)

*Problem*: Find the highest salary credited NOT on the 1st day of any month, along with employee name, age, and department.

*Solution*:
sql
SELECT 
    p.AMOUNT AS SALARY,
    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
    d.DEPARTMENT_NAME
FROM PAYMENTS p
INNER JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
INNER JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
WHERE DAY(p.PAYMENT_TIME) <> 1
ORDER BY p.AMOUNT DESC
LIMIT 1


*Expected Output*:
| SALARY   | NAME        | AGE | DEPARTMENT_NAME |
|----------|-------------|-----|-----------------|
| 74998.00 | Emily Brown | 32  | Sales           |

*Query Breakdown*:
1. WHERE DAY(p.PAYMENT_TIME) <> 1 - Filters out payments made on the 1st
2. CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) - Combines first and last name
3. TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) - Calculates age from date of birth
4. ORDER BY p.AMOUNT DESC LIMIT 1 - Gets the highest salary

---

## 🖥 Expected Console Output


=== Starting BFHL Webhook Challenge ===

Step 1: Generating webhook...
Webhook URL: https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA
Access Token: eyJhbGciOiJIUzI1NiIs...

Step 2: Determining question...
Last two digits: 47
Question type: ODD (Question 1)

Step 3: SQL Solution:
SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME...

Step 4: Submitting solution...
Submission status: 200 OK
Response: {"status":"success","message":"Solution submitted successfully"}

=== Challenge Completed Successfully! ===


---

## 🔧 Troubleshooting

### Issue: Connection refused or Connection timeout

*Cause*: Cannot reach the BFHL API  
*Solution*:
- Check your internet connection
- Verify the API endpoints are accessible
- Try running: curl https://bfhldevapigw.healthrx.co.in

### Issue: 401 Unauthorized

*Cause*: JWT token issue  
*Solution*:
- Ensure you're using the accessToken from the webhook response
- Check that the Authorization header is properly set
- Verify token format: should be in the header, not in the body

### Issue: 400 Bad Request

*Cause*: Invalid request payload  
*Solution*:
- Check that your SQL query is properly formatted
- Ensure no extra spaces or special characters
- Verify JSON structure matches the API requirements

### Issue: Maven build failed

*Cause*: Dependency or Java version issues  
*Solution*:
bash
# Clean Maven cache
mvn clean

# Update dependencies
mvn dependency:resolve

# Check Java version
java -version  # Should be 17+


### Issue: Class not found when running JAR

*Cause*: JAR file not built correctly  
*Solution*:
bash
mvn clean package -DskipTests
java -jar target/webhook-challenge.jar


---

## 📦 Building for Submission

### Create the JAR File

bash
mvn clean package


The JAR file will be created at: target/webhook-challenge.jar

### Upload to GitHub

bash
# Initialize Git repository (if not already done)
git init
git add .
git commit -m "Initial commit - BFHL Webhook Challenge"

# Create GitHub repository and push
git remote add origin https://github.com/YOUR_USERNAME/webhook-challenge.git
git branch -M main
git push -u origin main


### Create a GitHub Release with JAR

1. Go to your GitHub repository
2. Click *Releases* → *Create a new release*
3. Tag version: v1.0.0
4. Release title: BFHL Webhook Challenge - v1.0.0
5. Upload webhook-challenge.jar from the target/ folder
6. Publish release
7. Copy the direct download link (right-click on JAR file → Copy link)

*RAW JAR Link Format*:

https://github.com/YOUR_USERNAME/webhook-challenge/releases/download/v1.0.0/webhook-challenge.jar


---

## 📝 Submission Checklist

Before submitting to the form, ensure:

- [ ] ✅ Updated personal details (name, regNo, email) in WebhookRunner.java
- [ ] ✅ Tested the application locally and received success response
- [ ] ✅ Built the JAR file using mvn clean package
- [ ] ✅ Created public GitHub repository
- [ ] ✅ Pushed all code to GitHub
- [ ] ✅ Created GitHub release with JAR file attached
- [ ] ✅ Copied RAW downloadable link to JAR
- [ ] ✅ Repository visibility set to *Public*

### Submit Here
*Form Link*: https://forms.office.com/r/2cSHMsAbgr

*Required Information*:
- GitHub Repository URL: https://github.com/YOUR_USERNAME/webhook-challenge.git
- RAW JAR Download Link: https://github.com/YOUR_USERNAME/webhook-challenge/releases/download/v1.0.0/webhook-challenge.jar

---

## 🏗 Technical Architecture

### Key Components

1. *WebhookChallengeApplication.java*
   - Main Spring Boot application class
   - Entry point with @SpringBootApplication

2. *WebhookRunner.java*
   - Implements CommandLineRunner
   - Executes automatically on application startup
   - Contains all business logic

3. *Model Classes*
   - WebhookRequest: Request payload for webhook generation
   - WebhookResponse: Response containing webhook URL and token
   - SolutionRequest: Request payload for solution submission

### Dependencies

- *Spring Boot Starter Web* (3.2.0): Core web functionality
- *Jackson Databind*: JSON serialization/deserialization
- *Lombok* (Optional): Reduces boilerplate code

### API Endpoints Used

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA | Generate webhook and get token |
| POST | https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA | Submit SQL solution |

---

## 🎓 Learning Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [RestTemplate Guide](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html)
- [Maven Getting Started](https://maven.apache.org/guides/getting-started/)
- [SQL Joins Tutorial](https://www.w3schools.com/sql/sql_join.asp)

---

## 📄 License

This project is created for educational purposes as part of the BFHL recruitment challenge.

---

## 👤 Author

*Your Name*  
Registration Number: YOUR_REG_NO  
Email: your@email.com

---

## 🙋 Support

If you encounter any issues:

1. Check the *Troubleshooting* section above
2. Review the console output for error messages
3. Verify all prerequisites are installed correctly
4. Ensure your internet connection is stable

---

## ✨ Features Implemented

- ✅ Automatic webhook generation on startup
- ✅ JWT authentication handling
- ✅ Dynamic question selection based on registration number
- ✅ Robust error handling and logging
- ✅ Clean code architecture with separation of concerns
- ✅ Production-ready Spring Boot application
- ✅ Comprehensive documentation

---

*Good Luck with Your Submission! 🚀*
