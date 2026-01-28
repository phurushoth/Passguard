# PassGuard

A secure command-line password manager for storing and retrieving encrypted credentials.

## Overview

PassGuard is a lightweight Java application that provides secure storage for passwords and sensitive credentials. It uses **AES encryption with PBKDF2 key derivation** to protect your data, ensuring that all stored passwords are encrypted both at rest and in transit.

## Features

- 🔐 **AES/CBC/PKCS5 Encryption**: Military-grade encryption for your sensitive data
- 🔑 **PBKDF2 Key Derivation**: Secure master password-based key generation with 65536 iterations
- 💾 **Persistent Vault**: Encrypted vault file (`vault.enc`) for storing credentials
- 📋 **Multiple Operations**: Add, retrieve, and list stored credentials
- 🖥️ **Command-Line Interface**: Simple and intuitive CLI for easy access
- ✅ **Cross-Platform**: Runs on any system with Java installed

## Requirements

- Java 8 or higher
- No external dependencies (uses standard Java cryptography libraries)

## Installation

1. Clone or download the project files
2. Compile the Java file:
   ```bash
   javac PassGuard.java
   ```

## Usage

### Basic Syntax

```bash
java PassGuard <masterPassword> <command> [options]
```

### Commands

#### 1. **Add a new credential**
```bash
java PassGuard "your-master-password" add <service> <username> <password>
```

Example:
```bash
java PassGuard "MySecurePass123" add gmail john.doe@gmail.com myGmailPassword
```

#### 2. **Retrieve a credential**
```bash
java PassGuard "your-master-password" get <service>
```

Example:
```bash
java PassGuard "MySecurePass123" get gmail
```

Output:
```
Service: gmail
Username: john.doe@gmail.com
Password: myGmailPassword
```

#### 3. **List all stored services**
```bash
java PassGuard "your-master-password" list
```

Output:
```
Services stored:
- gmail
- github
- aws
```

## How It Works

### Security Architecture

1. **Master Password**: You provide a master password which is used to derive the encryption key
2. **Key Derivation**: PassGuard uses PBKDF2 with:
   - Algorithm: PBKDF2WithHmacSHA256
   - Iterations: 65536 (industry standard)
   - Key Length: 256 bits
   - Salt: Static 8-byte salt "12345678"

3. **Encryption**: 
   - Algorithm: AES (Advanced Encryption Standard)
   - Mode: CBC (Cipher Block Chaining)
   - Padding: PKCS5
   - IV (Initialization Vector): Derived from the key

4. **Storage**: All credentials are stored in an encrypted `vault.enc` file

### Data Format

Credentials are stored internally in the following format:
```
service,username,password
service,username,password
...
```

The entire content is then encrypted and written to `vault.enc`.

## Security Considerations

⚠️ **Important Security Notes:**

- **Master Password**: Choose a strong, unique master password. This is your only protection against unauthorized access.
- **Vault File**: The `vault.enc` file contains all your encrypted credentials. Keep it safe and backed up.
- **Hardcoded Salt**: The salt used for key derivation is currently hardcoded. For production use, consider implementing a random, unique salt.
- **Local Storage**: Credentials are stored locally on your machine. Ensure your system is secure against malware and unauthorized access.
- **No Multi-User Support**: The current implementation doesn't support multiple users with different master passwords.

## Example Workflow

```bash
# Create vault and add credentials
java PassGuard "myMasterPassword" add github myusername mytoken123
java PassGuard "myMasterPassword" add aws admin-user aws-secret-key

# List all stored services
java PassGuard "myMasterPassword" list

# Retrieve a specific credential
java PassGuard "myMasterPassword" get github
```

## Project Structure

```
PassGuard/
├── PassGuard.java    # Main application source code
├── vault.enc         # Encrypted vault file (created on first use)
└── README.md         # This file
```

## Limitations

- Static salt for key derivation (not randomized per vault)
- No built-in password strength validation
- No auto-lock or timeout features
- Master password must be provided on each command
- Single master password for all credentials
- No backup/recovery mechanism for forgotten master passwords

## Future Enhancements

- Random salt generation for improved security
- Password strength validation
- Session/timeout-based auto-locking
- Multiple user support
- Update/delete credential functionality
- GUI interface
- Database backend for larger credential storage
- Two-factor authentication (2FA) support

## License

This project is provided as-is for personal use. Please use it responsibly and ensure compliance with your organization's security policies.

## Disclaimer

PassGuard is a personal password management tool. While it implements industry-standard encryption practices, it should be used with caution. The authors are not responsible for any data loss or unauthorized access to credentials. For critical applications, consider using established password managers like Bitwarden, 1Password, or Dashlane.

## Contributing

Contributions are welcome! Feel free to submit issues and pull requests to improve the project.

## Support

For issues, questions, or suggestions, please open an issue in the project repository.
