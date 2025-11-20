import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { jobsAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import JobCard from '../components/JobCard';

const Home = () => {
  const { user } = useAuth();
  const [featuredJobs, setFeaturedJobs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchFeaturedJobs();
  }, []);

  const fetchFeaturedJobs = async () => {
    try {
      const response = await jobsAPI.getFeatured();
      setFeaturedJobs(response.data.slice(0, 6));
    } catch (error) {
      console.error('Error fetching featured jobs:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      {/* Hero Section */}
      <div className="bg-gradient-to-r from-primary-600 to-primary-800 rounded-lg shadow-xl p-8 mb-8 text-white">
        <h1 className="text-4xl font-bold mb-4">
          Welcome back, {user?.firstName}!
        </h1>
        <p className="text-xl mb-6">
          {user?.userType === 'JOB_SEEKER'
            ? 'Find your dream job in Singapore'
            : 'Find the perfect candidates for your company'}
        </p>
        <div className="flex space-x-4">
          <Link
            to="/jobs"
            className="bg-white text-primary-600 px-6 py-3 rounded-md font-semibold hover:bg-gray-100 transition"
          >
            Browse Jobs
          </Link>
          {user?.userType === 'EMPLOYER' && (
            <Link
              to="/post-job"
              className="bg-primary-500 text-white px-6 py-3 rounded-md font-semibold hover:bg-primary-400 transition"
            >
              Post a Job
            </Link>
          )}
        </div>
      </div>

      {/* Stats Section */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-gray-500 text-sm font-medium">Active Jobs</h3>
          <p className="text-3xl font-bold text-gray-900 mt-2">1,234</p>
        </div>
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-gray-500 text-sm font-medium">Companies</h3>
          <p className="text-3xl font-bold text-gray-900 mt-2">456</p>
        </div>
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-gray-500 text-sm font-medium">
            {user?.userType === 'JOB_SEEKER' ? 'Your Applications' : 'Applications Received'}
          </h3>
          <p className="text-3xl font-bold text-gray-900 mt-2">12</p>
        </div>
      </div>

      {/* Featured Jobs */}
      <div>
        <div className="flex justify-between items-center mb-6">
          <h2 className="text-2xl font-bold text-gray-900">Featured Jobs</h2>
          <Link to="/jobs" className="text-primary-600 hover:text-primary-700 font-medium">
            View all →
          </Link>
        </div>

        {loading ? (
          <div className="flex justify-center py-12">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
          </div>
        ) : featuredJobs.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {featuredJobs.map((job: any) => (
              <JobCard key={job.id} job={job} />
            ))}
          </div>
        ) : (
          <div className="text-center py-12 bg-white rounded-lg shadow">
            <p className="text-gray-500">No featured jobs available at the moment.</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default Home;

