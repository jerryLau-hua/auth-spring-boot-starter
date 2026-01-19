# Changelog

All notable changes to the Auth Spring Boot Starter will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.1] - 2026-01-15

### 🔒 Security
- **CRITICAL**: Added JWT secret key validation on startup - prevents use of default secret in production
- Fixed token logging security issue - tokens are now masked in logs (only first 10 characters shown)
- Enhanced error handling - no longer exposes sensitive information in exceptions

### ✨ Added
- Custom `TokenException` with detailed error codes (`EXPIRED`, `INVALID_SIGNATURE`, `MALFORMED`, etc.)
- `AuthConstants` class for centralized constants (eliminates magic numbers)
- Spring Boot configuration metadata for IDE autocomplete support
- Input validation for all JWT utility methods
- Secure token masking in all log outputs

### 🔧 Changed
- Improved exception handling - exceptions are now properly propagated instead of being swallowed
- Optimized log levels:
  - Changed unauthorized requests from `WARN` to `DEBUG`
  - Token expiration messages now use `DEBUG` level
  - Only signature verification failures use `ERROR` level
- Enhanced `JwtUtil` with comprehensive parameter validation
- Improved `AuthInterceptor` error handling and logging

### 🐛 Fixed
- Fixed issue where exceptions were caught and logged but not properly handled
- Fixed potential `NullPointerException` when `userId` is null
- Fixed token extraction returning null when header is malformed
- Fixed default secret key not being validated

### 📝 Documentation
- Added `CHANGELOG.md` for version history tracking
- Updated code comments with proper JavaDoc annotations
- Added security warnings in configuration

## [1.0.0] - 2026-01-15

### ✨ Initial Release

#### Core Features
- JWT Token generation and validation
- Automatic authentication interceptor
- ThreadLocal user context management
- Flexible configuration options

#### Extended Features
- Permission annotation system (`@RequireRole`, `@RequirePermission`)
- User information caching
- Token refresh mechanism
- Login event publishing

#### Components
- `JwtUtil` - JWT token operations
- `TokenHolder` - ThreadLocal user context
- `AuthInterceptor` - Authentication interceptor
- `PermissionInterceptor` - Permission checking interceptor
- `AuthAutoConfiguration` - Spring Boot auto-configuration
- `AuthProperties` - Configuration properties

---

## Version Comparison

| Version | Security | Features | Stability |
| ------- | -------- | -------- | --------- |
| 1.0.1   | ⭐⭐⭐⭐⭐    | ⭐⭐⭐⭐⭐    | ⭐⭐⭐⭐⭐     |
| 1.0.0   | ⭐⭐⭐☆☆    | ⭐⭐⭐⭐⭐    | ⭐⭐⭐⭐☆     |

---

## Upgrade Guide

### From 1.0.0 to 1.0.1

**Breaking Changes**: None

**Required Actions**:
1. **Configure JWT Secret**: The default secret is no longer allowed in production
   ```yaml
   auth:
     jwt-secret: ${JWT_SECRET:your-256-bit-secret-key}
   ```
2. Update error handling code if catching generic exceptions from `JwtUtil` (now throws `TokenException`)

**Recommended Actions**:
1. Review log levels in your logging configuration
2. Update exception handling to catch `TokenException` specifically
3. Test token-related error scenarios

**No Database Changes**: This release does not require any schema updates

---

## Security Advisories

### 1.0.0 - Default Secret Key Vulnerability
**Severity**: CRITICAL  
**Status**: Fixed in 1.0.1

**Description**: Version 1.0.0 allowed use of default JWT secret key in production, potentially compromising token security.

**Mitigation**: Upgrade to 1.0.1 or manually configure a unique secret key.

---

## Roadmap

### [1.1.0] - Planned
- [ ] Token blacklist support (for logout)
- [ ] Unit test coverage (>80%)
- [ ] Health check endpoint
- [ ] Metrics and monitoring support

### [1.2.0] - Planned
- [ ] OAuth2 integration
- [ ] Multi-tenancy support
- [ ] Rate limiting
- [ ] Advanced caching strategies

---

For full commit history, see [GitHub Releases](https://github.com/your-org/auth-spring-boot-starter/releases)
