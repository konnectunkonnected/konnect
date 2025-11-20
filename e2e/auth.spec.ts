import { test, expect } from '@playwright/test';

test.describe('Authentication Flow', () => {
  const timestamp = Date.now();
  const testJobSeeker = {
    email: `jobseeker${timestamp}@test.com`,
    password: 'Test@123456',
    firstName: 'John',
    lastName: 'Doe',
    phone: `+659${timestamp.toString().slice(-7)}`,
  };

  const testEmployer = {
    email: `employer${timestamp}@test.com`,
    password: 'Test@123456',
    firstName: 'Jane',
    lastName: 'Smith',
    phone: `+658${timestamp.toString().slice(-7)}`,
  };

  test('should register a new job seeker', async ({ page }) => {
    await page.goto('/');
    
    // Click on Register link
    await page.click('text=Register');
    
    // Wait for registration page
    await expect(page).toHaveURL('/register');
    
    // Fill in registration form
    await page.fill('input[name="firstName"]', testJobSeeker.firstName);
    await page.fill('input[name="lastName"]', testJobSeeker.lastName);
    await page.fill('input[name="email"]', testJobSeeker.email);
    await page.fill('input[name="phone"]', testJobSeeker.phone);

    // Select Job Seeker user type
    await page.selectOption('select[name="userType"]', 'JOB_SEEKER');

    await page.fill('input[name="password"]', testJobSeeker.password);
    await page.fill('input[name="confirmPassword"]', testJobSeeker.password);
    
    // Submit form
    await page.click('button[type="submit"]');
    
    // Should redirect to jobs page after successful registration
    await expect(page).toHaveURL('/jobs', { timeout: 10000 });
    
    // Should see welcome message or user menu
    await expect(page.locator('text=John')).toBeVisible({ timeout: 5000 });
  });

  test('should register a new employer', async ({ page }) => {
    await page.goto('/register');

    // Fill in registration form
    await page.fill('input[name="firstName"]', testEmployer.firstName);
    await page.fill('input[name="lastName"]', testEmployer.lastName);
    await page.fill('input[name="email"]', testEmployer.email);
    await page.fill('input[name="phone"]', testEmployer.phone);

    // Select Employer user type
    await page.selectOption('select[name="userType"]', 'EMPLOYER');

    await page.fill('input[name="password"]', testEmployer.password);
    await page.fill('input[name="confirmPassword"]', testEmployer.password);
    
    // Submit form
    await page.click('button[type="submit"]');
    
    // Should redirect to jobs page after successful registration
    await expect(page).toHaveURL('/jobs', { timeout: 10000 });
    
    // Should see welcome message or user menu
    await expect(page.locator('text=Jane')).toBeVisible({ timeout: 5000 });
  });

  test('should login with existing user', async ({ page }) => {
    await page.goto('/login');
    
    // Fill in login form
    await page.fill('input[name="email"]', testJobSeeker.email);
    await page.fill('input[name="password"]', testJobSeeker.password);
    
    // Submit form
    await page.click('button[type="submit"]');
    
    // Should redirect to jobs page after successful login
    await expect(page).toHaveURL('/jobs', { timeout: 10000 });
    
    // Should see user name
    await expect(page.locator('text=John')).toBeVisible({ timeout: 5000 });
  });

  test('should show error for invalid credentials', async ({ page }) => {
    await page.goto('/login');

    // Fill in login form with wrong password
    await page.fill('input[name="email"]', 'nonexistent@example.com');
    await page.fill('input[name="password"]', 'WrongPassword123');

    // Submit form
    await page.click('button[type="submit"]');

    // Should show error message (check for the error div with proper wait)
    const errorDiv = page.locator('.bg-red-50');
    await expect(errorDiv).toBeVisible({ timeout: 10000 });

    // Verify error message content
    await expect(page.locator('text=/invalid|failed|wrong/i')).toBeVisible();
  });

  test('should logout successfully', async ({ page }) => {
    // Register a new user first
    await page.goto('/register');
    const uniqueEmail = `logout-test-${Date.now()}@example.com`;
    await page.fill('input[name="email"]', uniqueEmail);
    await page.fill('input[name="password"]', testJobSeeker.password);
    await page.fill('input[name="confirmPassword"]', testJobSeeker.password);
    await page.fill('input[name="firstName"]', testJobSeeker.firstName);
    await page.fill('input[name="lastName"]', testJobSeeker.lastName);
    await page.fill('input[name="phone"]', `+659${Date.now().toString().slice(-7)}`);
    await page.selectOption('select[name="userType"]', 'JOB_SEEKER');
    await page.click('button[type="submit"]');
    await expect(page).toHaveURL('/jobs', { timeout: 10000 });

    // Logout
    await page.click('text=Logout');

    // Should redirect to home page or login page
    await page.waitForTimeout(1000);
    const currentUrl = page.url();
    expect(currentUrl === 'http://localhost:3000/' || currentUrl === 'http://localhost:3000/login').toBeTruthy();
  });

  test('should validate required fields', async ({ page }) => {
    await page.goto('/register');

    // Remove required attribute to test custom validation
    await page.evaluate(() => {
      document.querySelectorAll('input[required]').forEach(input => {
        input.removeAttribute('required');
      });
    });

    // Try to submit without filling any fields
    await page.click('button[type="submit"]');

    // Wait for potential error message
    await page.waitForTimeout(1000);

    // The form should still be on the register page (not navigated away)
    await expect(page).toHaveURL('/register');
  });

  test('should validate password match', async ({ page }) => {
    await page.goto('/register');

    await page.fill('input[name="firstName"]', 'Test');
    await page.fill('input[name="lastName"]', 'User');
    await page.fill('input[name="email"]', 'test@example.com');
    await page.fill('input[name="phone"]', '+6591234567');
    await page.fill('input[name="password"]', 'Password123');
    await page.fill('input[name="confirmPassword"]', 'DifferentPassword123');
    
    await page.click('button[type="submit"]');
    
    // Should show password mismatch error
    await expect(page.locator('text=/password.*match/i')).toBeVisible({ timeout: 5000 });
  });
});

