import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import JobCard from '../JobCard';

const mockJob = {
  id: '123e4567-e89b-12d3-a456-426614174000',
  title: 'Software Engineer',
  company: {
    id: '123e4567-e89b-12d3-a456-426614174001',
    name: 'Tech Company',
    logoUrl: null,
  },
  location: 'Singapore',
  jobType: 'FULL_TIME',
  salaryMin: 5000,
  salaryMax: 8000,
  salaryCurrency: 'SGD',
  salaryPeriod: 'MONTHLY',
  description: 'Great opportunity for a software engineer',
  requirements: 'Java, Spring Boot',
  publishedAt: '2024-01-01T00:00:00',
  isFeatured: false,
  isUrgent: false,
  viewsCount: 100,
  applicationsCount: 10,
};

// Helper function to render with router
const renderWithRouter = (component: React.ReactElement) => {
  return render(<BrowserRouter>{component}</BrowserRouter>);
};

describe('JobCard', () => {
  it('should render job title', () => {
    renderWithRouter(<JobCard job={mockJob} />);
    expect(screen.getByText('Software Engineer')).toBeInTheDocument();
  });

  it('should render company name', () => {
    renderWithRouter(<JobCard job={mockJob} />);
    expect(screen.getByText('Tech Company')).toBeInTheDocument();
  });

  it('should render location', () => {
    renderWithRouter(<JobCard job={mockJob} />);
    expect(screen.getByText(/Singapore/i)).toBeInTheDocument();
  });

  it('should render salary range', () => {
    renderWithRouter(<JobCard job={mockJob} />);
    const salaryText = screen.getByText(/5000.*8000/);
    expect(salaryText).toBeInTheDocument();
  });

  it('should render job type', () => {
    renderWithRouter(<JobCard job={mockJob} />);
    expect(screen.getByText(/Full Time/i)).toBeInTheDocument();
  });

  it('should show featured badge when job is featured', () => {
    const featuredJob = { ...mockJob, isFeatured: true };
    renderWithRouter(<JobCard job={featuredJob} />);
    expect(screen.getByText(/featured/i)).toBeInTheDocument();
  });

  it('should show urgent badge when job is urgent', () => {
    const urgentJob = { ...mockJob, isUrgent: true };
    renderWithRouter(<JobCard job={urgentJob} />);
    expect(screen.getByText(/urgent/i)).toBeInTheDocument();
  });

  it('should display view count', () => {
    renderWithRouter(<JobCard job={mockJob} />);
    expect(screen.getByText(/100.*views/i)).toBeInTheDocument();
  });

  it('should display application count', () => {
    renderWithRouter(<JobCard job={mockJob} />);
    expect(screen.getByText(/10.*applications/i)).toBeInTheDocument();
  });

  it('should have a link to job details page', () => {
    renderWithRouter(<JobCard job={mockJob} />);
    const link = screen.getByRole('link');
    expect(link).toHaveAttribute('href', `/jobs/${mockJob.id}`);
  });

  it('should handle missing salary gracefully', () => {
    const jobWithoutSalary = { ...mockJob, salaryMin: null, salaryMax: null };
    renderWithRouter(<JobCard job={jobWithoutSalary} />);
    expect(screen.getByText(/negotiable/i)).toBeInTheDocument();
  });
});

