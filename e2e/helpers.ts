import { Page } from '@playwright/test';

export async function loginAsJobSeeker(page: Page, email: string, password: string) {
  await page.goto('/login');
  await page.fill('input[name="email"]', email);
  await page.fill('input[name="password"]', password);
  await page.click('button[type="submit"]');
  await page.waitForURL('/jobs', { timeout: 10000 });
}

export async function loginAsEmployer(page: Page, email: string, password: string) {
  await page.goto('/login');
  await page.fill('input[name="email"]', email);
  await page.fill('input[name="password"]', password);
  await page.click('button[type="submit"]');
  await page.waitForURL('/jobs', { timeout: 10000 });
}

export async function registerUser(
  page: Page,
  userData: {
    email: string;
    password: string;
    firstName: string;
    lastName: string;
    phone: string;
    userType: 'JOB_SEEKER' | 'EMPLOYER';
  }
) {
  await page.goto('/register');
  await page.fill('input[name="email"]', userData.email);
  await page.fill('input[name="password"]', userData.password);
  await page.fill('input[name="confirmPassword"]', userData.password);
  await page.fill('input[name="firstName"]', userData.firstName);
  await page.fill('input[name="lastName"]', userData.lastName);
  await page.fill('input[name="phone"]', userData.phone);
  await page.click(`input[value="${userData.userType}"]`);
  await page.click('button[type="submit"]');
  await page.waitForURL('/jobs', { timeout: 10000 });
}

export async function logout(page: Page) {
  await page.click('text=Logout');
  await page.waitForURL('/', { timeout: 5000 });
}

export function generateTestUser(prefix: string = 'test') {
  const timestamp = Date.now();
  return {
    email: `${prefix}${timestamp}@test.com`,
    password: 'Test@123456',
    firstName: 'Test',
    lastName: 'User',
    phone: `+659${timestamp.toString().slice(-7)}`,
  };
}

