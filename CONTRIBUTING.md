# Contributing to Konnect

First off, thank you for considering contributing to Konnect! It's people like you that make Konnect such a great platform for connecting Singapore's workforce with opportunities.

## 📋 Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Setup](#development-setup)
- [How to Contribute](#how-to-contribute)
- [Coding Standards](#coding-standards)
- [Commit Guidelines](#commit-guidelines)
- [Pull Request Process](#pull-request-process)
- [Testing Guidelines](#testing-guidelines)
- [Reporting Bugs](#reporting-bugs)
- [Suggesting Enhancements](#suggesting-enhancements)

## 🤝 Code of Conduct

This project and everyone participating in it is governed by our Code of Conduct. By participating, you are expected to uphold this code. Please report unacceptable behavior to [conduct@konnect.sg](mailto:conduct@konnect.sg).

### Our Pledge

We pledge to make participation in our project a harassment-free experience for everyone, regardless of age, body size, disability, ethnicity, sex characteristics, gender identity and expression, level of experience, education, socio-economic status, nationality, personal appearance, race, religion, or sexual identity and orientation.

## 🚀 Getting Started

### Prerequisites

Before you begin, ensure you have the following installed:

**Backend:**
- Java 17+
- Maven 3.8+
- PostgreSQL 15+

**Frontend (Web):**
- Node.js 20+
- npm 10+

**Mobile:**
- Node.js 20+
- Expo CLI
- iOS Simulator (Mac) or Android Studio

### Development Setup

1. **Fork the repository**
   ```bash
   git clone https://github.com/your-username/konnect.git
   cd konnect
   ```

2. **Set up Backend**
   ```bash
   cd backend
   cp .env.example .env
   # Edit .env with your configuration
   mvn clean install
   mvn spring-boot:run
   ```

3. **Set up Web Frontend**
   ```bash
   cd web
   cp .env.example .env
   # Edit .env with your configuration
   npm install
   npm run dev
   ```

4. **Set up Mobile App**
   ```bash
   cd mobile
   cp .env.example .env
   # Edit .env with your configuration
   npm install
   npm start
   ```

## 💻 How to Contribute

### Types of Contributions

We welcome many types of contributions:

- 🐛 **Bug fixes**
- ✨ **New features**
- 📝 **Documentation improvements**
- 🧪 **Tests**
- 🎨 **UI/UX improvements**
- ♿ **Accessibility improvements**
- 🌐 **Translations**
- 🔧 **Performance improvements**

### Contribution Workflow

1. **Find an issue to work on**
   - Check the [Issues](https://github.com/your-org/konnect/issues) page
   - Look for issues labeled `good first issue` or `help wanted`
   - Comment on the issue to let others know you're working on it

2. **Create a branch**
   ```bash
   git checkout -b feature/your-feature-name
   # or
   git checkout -b fix/your-bug-fix
   ```

3. **Make your changes**
   - Write clean, readable code
   - Follow our coding standards (see below)
   - Add tests for your changes
   - Update documentation if needed

4. **Test your changes**
   ```bash
   # Backend
   cd backend && mvn test
   
   # Frontend
   cd web && npm test
   
   # E2E tests
   npx playwright test
   ```

5. **Commit your changes**
   ```bash
   git add .
   git commit -m "feat: add amazing feature"
   ```

6. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```

7. **Open a Pull Request**
   - Go to the original repository
   - Click "New Pull Request"
   - Select your branch
   - Fill in the PR template
   - Request review from maintainers

## 📏 Coding Standards

### General Principles

- Write clean, readable, and maintainable code
- Follow SOLID principles
- Keep functions small and focused (single responsibility)
- Use meaningful variable and function names
- Add comments for complex logic
- Avoid code duplication (DRY principle)

### Java (Backend)

**Style Guide:**
- Follow [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- Use 4 spaces for indentation
- Maximum line length: 120 characters
- Use meaningful class and method names
- Add Javadoc comments for public methods

**Example:**
```java
/**
 * Creates a new job posting.
 * 
 * @param request the job creation request
 * @param userId the ID of the user creating the job
 * @return the created job response
 * @throws BadRequestException if the request is invalid
 */
@Transactional
public JobResponse createJob(CreateJobRequest request, UUID userId) {
    // Implementation
}
```

**Naming Conventions:**
- Classes: `PascalCase` (e.g., `JobService`)
- Methods: `camelCase` (e.g., `createJob`)
- Constants: `UPPER_SNAKE_CASE` (e.g., `MAX_RETRY_ATTEMPTS`)
- Variables: `camelCase` (e.g., `jobResponse`)

### TypeScript/JavaScript (Frontend)

**Style Guide:**
- Follow [Airbnb JavaScript Style Guide](https://github.com/airbnb/javascript)
- Use 2 spaces for indentation
- Use single quotes for strings
- Use trailing commas
- Use TypeScript for type safety

**Example:**
```typescript
interface JobCardProps {
  job: Job;
  onApply: (jobId: string) => void;
}

export const JobCard: React.FC<JobCardProps> = ({ job, onApply }) => {
  const handleApply = useCallback(() => {
    onApply(job.id);
  }, [job.id, onApply]);

  return (
    <div className="job-card">
      <h3>{job.title}</h3>
      <button onClick={handleApply}>Apply Now</button>
    </div>
  );
};
```

**Naming Conventions:**
- Components: `PascalCase` (e.g., `JobCard`)
- Functions: `camelCase` (e.g., `handleApply`)
- Constants: `UPPER_SNAKE_CASE` (e.g., `API_BASE_URL`)
- Files: `PascalCase` for components, `camelCase` for utilities

### CSS/Tailwind

- Use Tailwind utility classes where possible
- Follow mobile-first responsive design
- Maintain consistent spacing and colors
- Use semantic class names for custom CSS

## 📝 Commit Guidelines

We follow [Conventional Commits](https://www.conventionalcommits.org/) specification.

### Commit Message Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types

- `feat`: A new feature
- `fix`: A bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, missing semi-colons, etc.)
- `refactor`: Code refactoring
- `perf`: Performance improvements
- `test`: Adding or updating tests
- `chore`: Maintenance tasks (dependencies, build, etc.)
- `ci`: CI/CD changes

### Examples

```bash
feat(jobs): add job search filtering

Add advanced filtering options for job search including:
- Location-based filtering
- Salary range filtering
- Job type filtering

Closes #123

fix(auth): resolve token refresh issue

Fixed a bug where refresh tokens were not properly validated,
causing users to be logged out unexpectedly.

Fixes #456

docs(readme): update setup instructions

Updated the README with clearer setup instructions for new contributors.

test(jobs): add unit tests for JobService

Added comprehensive unit tests for JobService covering all CRUD operations.

chore(deps): update Spring Boot to 3.2.1

Updated Spring Boot and related dependencies to latest stable versions.
```

### Commit Best Practices

- Use the imperative mood ("add" not "added" or "adds")
- Keep the subject line under 72 characters
- Separate subject from body with a blank line
- Wrap the body at 72 characters
- Reference issues and pull requests in the footer

## 🔄 Pull Request Process

### Before Submitting

- [ ] Code follows the project's coding standards
- [ ] All tests pass locally
- [ ] New tests added for new features
- [ ] Documentation updated (if applicable)
- [ ] No merge conflicts with main branch
- [ ] Commit messages follow conventional commits
- [ ] PR description is clear and complete

### PR Template

When creating a pull request, please fill out the template:

```markdown
## Description
Brief description of what this PR does.

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Related Issue
Closes #(issue number)

## How to Test
1. Step 1
2. Step 2
3. Expected result

## Screenshots (if applicable)
Add screenshots for UI changes

## Checklist
- [ ] My code follows the style guidelines
- [ ] I have performed a self-review
- [ ] I have commented complex code
- [ ] I have updated documentation
- [ ] My changes generate no new warnings
- [ ] I have added tests
- [ ] All tests pass locally
```

### Review Process

1. **Automated Checks**
   - CI/CD pipeline runs automatically
   - All tests must pass
   - Code coverage must not decrease

2. **Code Review**
   - At least one approval required
   - Address all review comments
   - Request re-review after changes

3. **Merge**
   - Squash and merge (preferred)
   - Maintainers will merge approved PRs
   - Delete branch after merge

## 🧪 Testing Guidelines

### Test Coverage Requirements

- **Minimum coverage:** 70% overall
- **New features:** Must have >80% coverage
- **Bug fixes:** Must include regression tests
- **Critical paths:** 100% coverage required

### Testing Levels

**1. Unit Tests**
```java
// Backend example
@Test
void createJob_Success() {
    // Arrange
    CreateJobRequest request = createValidRequest();
    when(jobRepository.save(any())).thenReturn(mockJob);
    
    // Act
    JobResponse response = jobService.createJob(request, userId);
    
    // Assert
    assertNotNull(response);
    assertEquals(request.getTitle(), response.getTitle());
}
```

```typescript
// Frontend example
describe('JobCard', () => {
  it('should render job title', () => {
    render(<JobCard job={mockJob} onApply={jest.fn()} />);
    expect(screen.getByText(mockJob.title)).toBeInTheDocument();
  });
});
```

**2. Integration Tests**
```java
@SpringBootTest
@AutoConfigureMockMvc
class JobControllerIntegrationTest {
    @Test
    void createJob_WithValidToken_ReturnsCreated() {
        // Test full request flow with database
    }
}
```

**3. E2E Tests**
```typescript
test('user can apply for a job', async ({ page }) => {
  await page.goto('/jobs/123');
  await page.click('text=Apply Now');
  await expect(page).toHaveURL('/applications/success');
});
```

### Running Tests

```bash
# Backend - all tests
cd backend && mvn test

# Backend - specific test
mvn test -Dtest=AuthServiceTest

# Backend - with coverage
mvn clean test jacoco:report

# Frontend - all tests
cd web && npm test

# Frontend - with coverage
npm test -- --coverage

# E2E tests
npx playwright test

# E2E tests - specific test
npx playwright test auth.spec.ts
```

## 🐛 Reporting Bugs

### Before Submitting a Bug Report

- Check existing issues to avoid duplicates
- Verify the bug in the latest version
- Collect relevant information (logs, screenshots, etc.)

### Bug Report Template

```markdown
**Description**
A clear description of the bug.

**To Reproduce**
Steps to reproduce:
1. Go to '...'
2. Click on '...'
3. See error

**Expected Behavior**
What you expected to happen.

**Screenshots**
If applicable, add screenshots.

**Environment**
- OS: [e.g., Windows 11, macOS 14]
- Browser: [e.g., Chrome 120]
- Version: [e.g., 1.0.0]

**Additional Context**
Any other relevant information.

**Logs**
```
Paste relevant logs here
```
```

## ✨ Suggesting Enhancements

### Enhancement Template

```markdown
**Problem Statement**
Describe the problem or limitation.

**Proposed Solution**
Describe your proposed solution.

**Alternatives Considered**
Other approaches you've considered.

**Benefits**
How this enhances the platform.

**Implementation Complexity**
Estimated complexity (Low/Medium/High).

**Additional Context**
Mockups, references, examples.
```

## 🎨 Design Guidelines

### UI/UX Principles

- **Mobile-first:** Design for mobile, enhance for desktop
- **Accessibility:** WCAG 2.1 AA compliance minimum
- **Consistency:** Use design system components
- **Performance:** Optimize images, minimize bundle size
- **Internationalization:** Design for multi-language support

### Accessibility Requirements

- Use semantic HTML
- Provide alt text for images
- Ensure keyboard navigation
- Maintain color contrast (4.5:1 minimum)
- Use ARIA labels where appropriate

## 📚 Documentation

### When to Update Documentation

- Adding new features
- Changing APIs
- Updating configuration
- Fixing bugs that affect usage
- Adding dependencies

### Documentation Types

- **Code comments:** For complex logic
- **README:** Project overview and setup
- **API docs:** Swagger/OpenAPI
- **User guides:** In `/docs` folder
- **CHANGELOG:** Track all changes

## 🏷️ Issue Labels

- `bug`: Something isn't working
- `enhancement`: New feature or request
- `documentation`: Documentation improvements
- `good first issue`: Good for newcomers
- `help wanted`: Extra attention needed
- `priority: high`: High priority issue
- `priority: low`: Low priority issue
- `wontfix`: This will not be worked on

## 🙏 Recognition

Contributors will be:
- Added to CONTRIBUTORS.md
- Credited in release notes
- Recognized in monthly updates

## 📞 Getting Help

- **Chat:** Join our Discord/Slack (coming soon)
- **Email:** dev@konnect.sg
- **Issues:** Use GitHub Issues for questions
- **Wiki:** Check project wiki for detailed guides

## 📄 License

By contributing, you agree that your contributions will be licensed under the same license as the project (MIT License).

---

Thank you for contributing to Konnect! 🎉

Made with ❤️ in Singapore 🇸🇬

