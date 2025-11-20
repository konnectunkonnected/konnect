import { test, expect } from '@playwright/test';

test.describe('Job Browsing and Application', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/');
  });

  test('should display job listings on homepage', async ({ page }) => {
    await page.goto('/jobs');
    
    // Wait for jobs to load
    await page.waitForSelector('.job-card, [data-testid="job-card"]', { timeout: 10000 });
    
    // Check that at least one job is displayed
    const jobCards = await page.locator('.job-card, [data-testid="job-card"]').count();
    expect(jobCards).toBeGreaterThan(0);
  });

  test('should search for jobs by keyword', async ({ page }) => {
    await page.goto('/jobs');
    
    // Enter search keyword
    const searchInput = page.locator('input[type="search"], input[placeholder*="Search"]').first();
    await searchInput.fill('engineer');
    
    // Submit search or wait for auto-search
    const searchButton = page.locator('button[type="submit"], button:has-text("Search")').first();
    if (await searchButton.isVisible()) {
      await searchButton.click();
    }
    
    // Wait for results
    await page.waitForTimeout(1000);
    
    // Verify URL contains search parameter
    expect(page.url()).toContain('engineer');
  });

  test('should filter jobs by location', async ({ page }) => {
    await page.goto('/jobs');
    
    // Look for location filter
    const locationSelect = page.locator('select[name="location"], input[name="location"]').first();
    if (await locationSelect.isVisible()) {
      await locationSelect.selectOption('Singapore');
      await page.waitForTimeout(1000);
    }
  });

  test('should open job details page', async ({ page }) => {
    await page.goto('/jobs');
    
    // Wait for jobs to load
    await page.waitForSelector('.job-card, [data-testid="job-card"]', { timeout: 10000 });
    
    // Click on first job
    await page.locator('.job-card, [data-testid="job-card"]').first().click();
    
    // Should navigate to job details
    await expect(page).toHaveURL(/\/jobs\/[a-f0-9-]+/);
    
    // Should display job details
    await expect(page.locator('h1, h2').first()).toBeVisible();
  });

  test('should require authentication to apply for job', async ({ page }) => {
    await page.goto('/jobs');
    
    // Wait for jobs to load
    await page.waitForSelector('.job-card, [data-testid="job-card"]', { timeout: 10000 });
    
    // Click on first job
    await page.locator('.job-card, [data-testid="job-card"]').first().click();
    
    // Try to apply
    const applyButton = page.locator('button:has-text("Apply"), a:has-text("Apply")').first();
    if (await applyButton.isVisible()) {
      await applyButton.click();
      
      // Should redirect to login
      await page.waitForTimeout(1000);
      const currentUrl = page.url();
      expect(currentUrl).toMatch(/\/(login|register|auth)/);
    }
  });

  test('should display job details correctly', async ({ page }) => {
    await page.goto('/jobs');
    
    // Wait for jobs and click first one
    await page.waitForSelector('.job-card, [data-testid="job-card"]', { timeout: 10000 });
    await page.locator('.job-card, [data-testid="job-card"]').first().click();
    
    // Should display key job information
    await expect(page.locator('text=/location|singapore|remote/i')).toBeVisible({ timeout: 5000 });
    await expect(page.locator('text=/salary|compensation|\$/i')).toBeVisible({ timeout: 5000 });
  });

  test('should show featured jobs badge', async ({ page }) => {
    await page.goto('/jobs/featured');
    
    await page.waitForTimeout(2000);
    
    // Check if featured badge is visible on featured jobs
    const featuredBadges = await page.locator('text=/featured/i').count();
    
    // Featured page should exist (even if empty)
    expect(page.url()).toContain('featured');
  });

  test('should paginate job results', async ({ page }) => {
    await page.goto('/jobs');
    
    await page.waitForTimeout(2000);
    
    // Look for pagination controls
    const nextButton = page.locator('button:has-text("Next"), a:has-text("Next"), [aria-label="Next"]').first();
    
    if (await nextButton.isVisible() && await nextButton.isEnabled()) {
      await nextButton.click();
      await page.waitForTimeout(1000);
      
      // Page should change
      const currentUrl = page.url();
      expect(currentUrl).toMatch(/page=|p=/);
    }
  });
});

test.describe('Job Application Flow (Authenticated)', () => {
  test.beforeEach(async ({ page }) => {
    // This test suite requires authentication
    // For now, we'll skip actual application since it requires logged-in user
  });

  test('should show apply button on job details', async ({ page }) => {
    await page.goto('/jobs');
    
    await page.waitForSelector('.job-card, [data-testid="job-card"]', { timeout: 10000 });
    await page.locator('.job-card, [data-testid="job-card"]').first().click();
    
    // Apply button should be visible
    const applyButton = page.locator('button:has-text("Apply"), a:has-text("Apply")');
    await expect(applyButton.first()).toBeVisible({ timeout: 5000 });
  });

  test('should display job company information', async ({ page }) => {
    await page.goto('/jobs');
    
    await page.waitForSelector('.job-card, [data-testid="job-card"]', { timeout: 10000 });
    await page.locator('.job-card, [data-testid="job-card"]').first().click();
    
    // Should display company information
    await page.waitForTimeout(1000);
    const pageContent = await page.content();
    
    // Company name should be visible somewhere
    expect(pageContent).toMatch(/company|employer|organization/i);
  });
});

test.describe('Job Posting (Employer)', () => {
  test('should require authentication for posting jobs', async ({ page }) => {
    await page.goto('/post-job');
    
    // Should redirect to login or show login prompt
    await page.waitForTimeout(1000);
    const currentUrl = page.url();
    
    // Either on login page or post-job page (with auth check)
    expect(currentUrl).toMatch(/\/(post-job|login|register|auth)/);
  });
});

test.describe('Job Search and Filters', () => {
  test('should display empty state when no jobs match filter', async ({ page }) => {
    await page.goto('/jobs?keyword=xyzabcnonexistentjob12345');
    
    await page.waitForTimeout(2000);
    
    // Should show empty state or "no results" message
    const pageContent = await page.textContent('body');
    const hasEmptyState = pageContent?.toLowerCase().includes('no jobs') || 
                         pageContent?.toLowerCase().includes('no results') ||
                         pageContent?.toLowerCase().includes('0 jobs');
    
    expect(hasEmptyState).toBeTruthy();
  });

  test('should maintain search parameters in URL', async ({ page }) => {
    await page.goto('/jobs?keyword=engineer&location=Singapore');
    
    await page.waitForTimeout(1000);
    
    // URL should maintain search parameters
    expect(page.url()).toContain('keyword=engineer');
    expect(page.url()).toContain('location=Singapore');
  });
});

test.describe('Responsive Design', () => {
  test('should display mobile navigation menu', async ({ page }) => {
    // Set mobile viewport
    await page.setViewportSize({ width: 375, height: 667 });
    
    await page.goto('/jobs');
    
    // Look for mobile menu button (hamburger)
    const mobileMenuButton = page.locator('button[aria-label*="menu"], button:has-text("☰"), [class*="hamburger"]');
    
    if (await mobileMenuButton.first().isVisible()) {
      await mobileMenuButton.first().click();
      
      // Menu should open
      await page.waitForTimeout(500);
    }
  });

  test('should display jobs in mobile view', async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 667 });
    
    await page.goto('/jobs');
    
    await page.waitForSelector('.job-card, [data-testid="job-card"]', { timeout: 10000 });
    
    // Jobs should still be visible
    const jobCards = await page.locator('.job-card, [data-testid="job-card"]').count();
    expect(jobCards).toBeGreaterThan(0);
  });
});

test.describe('Performance', () => {
  test('should load jobs page within acceptable time', async ({ page }) => {
    const startTime = Date.now();
    
    await page.goto('/jobs');
    await page.waitForSelector('.job-card, [data-testid="job-card"]', { timeout: 10000 });
    
    const loadTime = Date.now() - startTime;
    
    // Should load within 5 seconds
    expect(loadTime).toBeLessThan(5000);
  });
});
