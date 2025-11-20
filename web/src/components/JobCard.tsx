import { Link } from 'react-router-dom';

interface JobCardProps {
  job: {
    id: string;
    title: string;
    company: {
      name: string;
    };
    location: string;
    jobType: string;
    salaryMin?: number;
    salaryMax?: number;
    description: string;
    postedAt: string;
  };
}

const JobCard = ({ job }: JobCardProps) => {
  const formatSalary = () => {
    if (job.salaryMin && job.salaryMax) {
      return `$${job.salaryMin.toLocaleString()} - $${job.salaryMax.toLocaleString()}`;
    }
    return 'Salary not specified';
  };

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffTime = Math.abs(now.getTime() - date.getTime());
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    
    if (diffDays === 0) return 'Today';
    if (diffDays === 1) return 'Yesterday';
    if (diffDays < 7) return `${diffDays} days ago`;
    if (diffDays < 30) return `${Math.floor(diffDays / 7)} weeks ago`;
    return `${Math.floor(diffDays / 30)} months ago`;
  };

  return (
    <Link
      to={`/jobs/${job.id}`}
      className="block bg-white rounded-lg shadow-md hover:shadow-lg transition-shadow p-6"
    >
      <div className="flex justify-between items-start mb-2">
        <h3 className="text-xl font-semibold text-gray-900">{job.title}</h3>
        <span className="px-3 py-1 text-xs font-medium rounded-full bg-primary-100 text-primary-800">
          {job.jobType.replace('_', ' ')}
        </span>
      </div>
      <p className="text-gray-600 mb-2">{job.company.name}</p>
      <p className="text-gray-500 text-sm mb-3">📍 {job.location}</p>
      <p className="text-gray-700 mb-3 line-clamp-2">{job.description}</p>
      <div className="flex justify-between items-center">
        <span className="text-primary-600 font-semibold">{formatSalary()}</span>
        <span className="text-gray-400 text-sm">{formatDate(job.postedAt)}</span>
      </div>
    </Link>
  );
};

export default JobCard;

