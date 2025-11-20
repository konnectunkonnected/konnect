import { useAuth } from '../context/AuthContext';

const Profile = () => {
  const { user } = useAuth();

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-3xl font-bold text-gray-900 mb-8">My Profile</h1>

      <div className="bg-white rounded-lg shadow p-8">
        <div className="space-y-6">
          <div className="flex items-center space-x-4">
            <div className="w-20 h-20 bg-primary-600 rounded-full flex items-center justify-center text-white text-2xl font-bold">
              {user?.firstName[0]}{user?.lastName[0]}
            </div>
            <div>
              <h2 className="text-2xl font-semibold text-gray-900">
                {user?.firstName} {user?.lastName}
              </h2>
              <p className="text-gray-600">
                {user?.userType === 'JOB_SEEKER' ? 'Job Seeker' : 'Employer'}
              </p>
            </div>
          </div>

          <div className="border-t pt-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Contact Information</h3>
            <div className="space-y-3">
              <div>
                <span className="text-gray-500 text-sm">Email:</span>
                <p className="font-medium">{user?.email}</p>
              </div>
              {user?.phone && (
                <div>
                  <span className="text-gray-500 text-sm">Phone:</span>
                  <p className="font-medium">{user.phone}</p>
                </div>
              )}
            </div>
          </div>

          <div className="border-t pt-6">
            <button className="bg-primary-600 text-white px-6 py-2 rounded-md font-semibold hover:bg-primary-700 transition">
              Edit Profile
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Profile;

