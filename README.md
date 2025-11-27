# CTC SSO SAML - Keycloak SAML 2.0 Integration

A demo project integrating Single Sign-On (SSO) using SAML 2.0 with Keycloak Identity Provider. This application allows users to sign in once and access multiple different systems without needing to sign in again.

## 📋 Table of Contents

- [Overview](#overview)
- [System Requirements](#system-requirements)
- [Project Structure](#project-structure)
- [Installation and Setup](#installation-and-setup)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)

## 🎯 Overview

This project is a Spring Boot application integrated with Keycloak through SAML 2.0 protocol. The application supports:

- **SAML 2.0 Authentication**: User authentication through Keycloak IdP
- **Single Sign-On (SSO)**: Sign in once, access multiple applications
- **Single Logout (SLO)**: Log out from all applications simultaneously
- **Multiple Profiles**: Support for multiple profiles to run different instances with different configurations

### Main Components

- **Spring Boot 3.5.7**: Main framework
- **Spring Security SAML2**: Handles SAML 2.0 authentication
- **Thymeleaf**: Template engine for web UI
- **Keycloak**: Identity Provider (IdP) - requires separate configuration

## 💻 System Requirements

### Required

- **Java 21** or higher
- **Maven 3.6+** or use the Maven Wrapper (mvnw) included in the project
- **Keycloak Server** configured and running
- **Network access** to Keycloak server

### Optional

- Java-supporting IDE (IntelliJ IDEA, Eclipse, VS Code)
- Git for version management

## 📁 Project Structure

```
ctc-sso-saml/
├── src/
│   ├── main/
│   │   ├── java/com/saml/sso/login/
│   │   │   ├── LoginApplication.java          # Main application class
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java        # Spring Security configuration
│   │   │   └── controller/
│   │   │       └── HomeController.java        # Web controllers
│   │   └── resources/
│   │       ├── application.yml                # Default profile config (HRsystem - port 8082)
│   │       ├── application-app2.yml          # App2 profile config (Payrollsystem - port 8083)
│   │       ├── credentials/                   # SAML certificates (need to create)
│   │       │   ├── private-key.pem
│   │       │   └── certificate.pem
│   │       ├── templates/
│   │       │   └── home.html                  # Home page template
│   │       └── logback-spring.xml            # Logging configuration
│   └── test/                                  # Unit tests
├── pom.xml                                    # Maven dependencies
├── mvnw                                       # Maven wrapper (Unix)
├── mvnw.cmd                                   # Maven wrapper (Windows)
└── README.md                                  # This file
```

## 🚀 Installation and Setup

### Step 1: Clone repository

```bash
git clone <repository-url>
cd ctc-sso-saml
```

### Step 2: Check Java version

```bash
java -version
```

Ensure Java version is 21 or higher. If not installed, install Java 21:

```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-21-jdk

# Or use SDKMAN
sdk install java 21.0.0-tem
```

### Step 3: Create SAML Certificates

The project requires a certificate and private key to sign SAML requests. Create the directory and certificates:

```bash
mkdir -p src/main/resources/credentials
cd src/main/resources/credentials
```

#### Create private key and certificate:

```bash
# Create private key
openssl genrsa -out private-key.pem 2048

# Create certificate from private key (valid 365 days)
openssl req -new -x509 -key private-key.pem -out certificate.pem -days 365

# Or create self-signed certificate with detailed information
openssl req -new -x509 -key private-key.pem -out certificate.pem -days 365 \
  -subj "/C=VN/ST=State/L=City/O=Organization/CN=HRsystem"
```

**Note**: 
- This certificate will be used to sign SAML requests
- You need to configure this public key in Keycloak client configuration
- Ensure appropriate file permissions (chmod 600 for private-key.pem)

### Step 4: Configure Keycloak

Before running the application, you need to configure Keycloak:

1. **Create Realm** (if not exists):
   - Log in to Keycloak Admin Console
   - Create a new realm (e.g., `fukuoka-ninsho-idp`)

2. **Create SAML Client**:
   - Go to **Clients** → **Create client**
   - Select **SAML 2.0** protocol
   - Client ID: `HRsystem` (or `Payrollsystem` for app2 profile)
   - Client SAML processing URL: `http://10.1.45.26:8082/login/saml2/sso/keycloak`
   - Valid Redirect URIs: `http://10.1.45.26:8082/*`

3. **Configure SAML Client**:
   - **Settings** tab:
     - Client ID: `HRsystem`
     - Name: `HR System`
     - Enabled: `ON`
     - Client Protocol: `saml`
     - Valid Redirect URIs: `http://10.1.45.26:8082/*`
     - Base URL: `http://10.1.45.26:8082`
     - Master SAML Processing URL: `http://10.1.45.26:8082/login/saml2/sso/keycloak`
   - **Keys** tab:
     - Import public certificate from `certificate.pem` created in step 3
     - Or configure Keycloak to automatically sign responses

4. **Get Metadata URL**:
   - Go to **Realm Settings** → **SAML 2.0 Identity Provider Metadata**
   - Copy metadata URL (e.g., `http://10.1.45.26:8080/realms/fukuoka-ninsho-idp/protocol/saml/descriptor`)

### Step 5: Configure Environment Variables (Optional)

You can override default values using environment variables:

```bash
export SAML_IDP_METADATA_URL="http://10.1.45.26:8080/realms/fukuoka-ninsho-idp/protocol/saml/descriptor"
export SAML_SP_ENTITY_ID="HRsystem"
export SAML_SP_ACS_URL="http://10.1.45.26:8082/login/saml2/sso/keycloak"
export SAML_SP_SLO_URL="http://10.1.45.26:8082/logout/saml2/slo"
```

## ⚙️ Configuration

### Application Profiles

The project supports 2 profiles:

#### 1. Default Profile (HRsystem)
- **File**: `application.yml`
- **Port**: `8082`
- **Entity ID**: `HRsystem`
- **Server Name**: `HRsystem`

#### 2. App2 Profile (Payrollsystem)
- **File**: `application-app2.yml`
- **Port**: `8083`
- **Entity ID**: `Payrollsystem`
- **Server Name**: `Payrollsystem`

### Detailed Configuration

#### SAML Configuration

SAML parameters can be configured in `application.yml`:

```yaml
spring:
  security:
    saml2:
      relyingparty:
        registration:
          keycloak:
            assertingparty:
              metadata-uri: "${SAML_IDP_METADATA_URL:http://10.1.45.26:8080/realms/fukuoka-ninsho-idp/protocol/saml/descriptor}"
            entity-id: "${SAML_SP_ENTITY_ID:HRsystem}"
            signing:
              credentials:
                - private-key-location: classpath:credentials/private-key.pem
                  certificate-location: classpath:credentials/certificate.pem
            acs:
              location: "${SAML_SP_ACS_URL:http://10.1.45.26:${server.port}/login/saml2/sso/keycloak}"
              binding: POST
            singlelogout:
              binding: POST
              url: "${SAML_SP_SLO_URL:http://10.1.45.26:${server.port}/logout/saml2/slo}"
```

#### Security Configuration

Security is configured in `SecurityConfig.java`:
- CSRF protection is disabled for SAML endpoints
- SAML2 login, logout, and metadata endpoints are enabled
- All other requests require authentication

## ▶️ Running the Application

### Method 1: Using Maven Wrapper (Recommended)

#### Run with default profile (HRsystem - port 8082):

```bash
./mvnw spring-boot:run
```

#### Run with app2 profile (Payrollsystem - port 8083):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=app2
```

### Method 2: Using Maven directly

```bash
# Default profile
mvn spring-boot:run

# App2 profile
mvn spring-boot:run -Dspring-boot.run.profiles=app2
```

### Method 3: Build JAR and run

```bash
# Build project
./mvnw clean package

# Run with default profile
java -jar target/hr-system-saml-sample-0.0.1-SNAPSHOT.jar

# Run with app2 profile
java -jar target/hr-system-saml-sample-0.0.1-SNAPSHOT.jar --spring.profiles.active=app2
```

### Method 4: Run in IDE

1. Open project in IDE (IntelliJ IDEA, Eclipse, VS Code)
2. Import Maven project
3. Find `LoginApplication.java` class
4. Run with profile:
   - **Default**: Run `LoginApplication` class
   - **App2**: Run with VM options: `-Dspring.profiles.active=app2`

### Running multiple instances simultaneously

To test SSO with multiple applications, you can run both profiles at the same time:

**Terminal 1**:
```bash
./mvnw spring-boot:run
```

**Terminal 2**:
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=app2
```

After successful startup, access:
- HRsystem: http://localhost:8082
- Payrollsystem: http://localhost:8083

## 🧪 Testing

### Run Unit Tests

```bash
# Run all tests
./mvnw test

# Run tests with coverage report
./mvnw test jacoco:report
```

Coverage report will be created at: `target/site/jacoco/index.html`

### Manual Testing

1. **Access application**:
   ```
   http://localhost:8082
   ```

2. **Check redirect to Keycloak**:
   - Application will automatically redirect to Keycloak login page
   - Sign in with credentials from Keycloak

3. **Test SSO**:
   - After successful login in HRsystem
   - Open Payrollsystem (port 8083) in the same browser
   - You will be automatically signed in without entering credentials again

4. **Test Single Logout**:
   - Log out from one application
   - Check if session in the other application is invalidated

### Test with cURL

```bash
# Check metadata endpoint
curl http://localhost:8082/saml2/service-provider-metadata/keycloak

# Check health (will redirect to login if not authenticated)
curl -L http://localhost:8082/
```

## 🔍 Troubleshooting

### Common Issues

#### 1. Certificate not found

**Error**:
```
java.io.FileNotFoundException: class path resource [credentials/private-key.pem] cannot be opened
```

**Solution**:
- Ensure certificates are created in `src/main/resources/credentials/`
- Check file names are correct: `private-key.pem` and `certificate.pem`
- Rebuild project: `./mvnw clean package`

#### 2. Cannot connect to Keycloak

**Error**:
```
Unable to resolve metadata location
```

**Solution**:
- Check Keycloak server is running
- Check metadata URL in `application.yml`
- Check network/firewall settings
- Test metadata URL in browser: `http://10.1.45.26:8080/realms/fukuoka-ninsho-idp/protocol/saml/descriptor`

#### 3. SAML Response validation failed

**Error**:
```
SAML response validation failed
```

**Solution**:
- Check certificate has been imported into Keycloak client
- Ensure Entity ID matches between application and Keycloak
- Check ACS URL matches configuration in Keycloak
- Check clock skew (server time must be synchronized)

#### 4. Port already in use

**Error**:
```
Port 8082 is already in use
```

**Solution**:
```bash
# Find process using the port
lsof -i :8082
# or
netstat -tulpn | grep 8082

# Kill process
kill -9 <PID>

# Or change port in application.yml
```

#### 5. Incorrect Java version

**Error**:
```
Unsupported class file major version
```

**Solution**:
- Check Java version: `java -version`
- Install Java 21
- Ensure IDE uses correct Java version

### Debug Mode

To enable debug logging, add to `application.yml`:

```yaml
logging:
  level:
    root: DEBUG
    org.springframework.security: DEBUG
    org.springframework.security.saml2: DEBUG
```

### Check logs

Logs are written to:
- **Console**: Real-time logs
- **File**: `logs/app.log` (rolling daily)

View logs:
```bash
tail -f logs/app.log
```

## 📝 Notes

### Security Best Practices

1. **Private Key Protection**:
   - Do not commit private key to Git
   - Use environment variables or secret management
   - Set file permissions: `chmod 600 private-key.pem`

2. **HTTPS in Production**:
   - Always use HTTPS in production environment
   - Update URLs in configuration to use HTTPS

3. **Certificate Rotation**:
   - Rotate certificates periodically
   - Update both application and Keycloak when rotating
