import axios, { AxiosInstance, AxiosRequestConfig } from 'axios';
import * as SecureStore from 'expo-secure-store';
import Constants from 'expo-constants';

const API_URL = Constants.expoConfig?.extra?.apiUrl || 'http://localhost:8080/api';

class ApiService {
  private api: AxiosInstance;

  constructor() {
    this.api = axios.create({
      baseURL: API_URL,
      headers: {
        'Content-Type': 'application/json',
      },
    });

    // Request interceptor to add auth token
    this.api.interceptors.request.use(
      async (config) => {
        const token = await SecureStore.getItemAsync('accessToken');
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
      },
      (error) => {
        return Promise.reject(error);
      }
    );

    // Response interceptor to handle token refresh
    this.api.interceptors.response.use(
      (response) => response,
      async (error) => {
        const originalRequest = error.config;

        if (error.response?.status === 401 && !originalRequest._retry) {
          originalRequest._retry = true;

          try {
            const refreshToken = await SecureStore.getItemAsync('refreshToken');
            if (refreshToken) {
              const response = await axios.post(`${API_URL}/auth/refresh`, {
                refreshToken,
              });

              const { accessToken, refreshToken: newRefreshToken } = response.data;
              await SecureStore.setItemAsync('accessToken', accessToken);
              await SecureStore.setItemAsync('refreshToken', newRefreshToken);

              originalRequest.headers.Authorization = `Bearer ${accessToken}`;
              return this.api(originalRequest);
            }
          } catch (refreshError) {
            // Refresh failed, logout user
            await SecureStore.deleteItemAsync('accessToken');
            await SecureStore.deleteItemAsync('refreshToken');
            return Promise.reject(refreshError);
          }
        }

        return Promise.reject(error);
      }
    );
  }

  // Auth endpoints
  async register(data: {
    email: string;
    password: string;
    firstName: string;
    lastName: string;
    userType: string;
    phone?: string;
    preferredLanguage?: string;
  }) {
    const response = await this.api.post('/auth/register', data);
    return response.data;
  }

  async login(email: string, password: string) {
    const response = await this.api.post('/auth/login', { email, password });
    return response.data;
  }

  async logout() {
    const response = await this.api.post('/auth/logout');
    await SecureStore.deleteItemAsync('accessToken');
    await SecureStore.deleteItemAsync('refreshToken');
    return response.data;
  }

  // Job endpoints
  async getJobs(params?: {
    keyword?: string;
    location?: string;
    jobType?: string;
    page?: number;
    size?: number;
  }) {
    const response = await this.api.get('/jobs', { params });
    return response.data;
  }

  async getJobById(jobId: string) {
    const response = await this.api.get(`/jobs/${jobId}`);
    return response.data;
  }

  async getFeaturedJobs(page = 0, size = 10) {
    const response = await this.api.get('/jobs/featured', {
      params: { page, size },
    });
    return response.data;
  }

  async createJob(data: any) {
    const response = await this.api.post('/jobs', data);
    return response.data;
  }

  async updateJob(jobId: string, data: any) {
    const response = await this.api.put(`/jobs/${jobId}`, data);
    return response.data;
  }

  async publishJob(jobId: string) {
    const response = await this.api.post(`/jobs/${jobId}/publish`);
    return response.data;
  }

  async deleteJob(jobId: string) {
    const response = await this.api.delete(`/jobs/${jobId}`);
    return response.data;
  }

  // Application endpoints
  async applyForJob(data: {
    jobId: string;
    coverLetter?: string;
    resumeUrl?: string;
    expectedSalary?: number;
    availableFrom?: string;
  }) {
    const response = await this.api.post('/applications', data);
    return response.data;
  }

  async getMyApplications(page = 0, size = 20) {
    const response = await this.api.get('/applications/my-applications', {
      params: { page, size },
    });
    return response.data;
  }

  async getApplicationById(applicationId: string) {
    const response = await this.api.get(`/applications/${applicationId}`);
    return response.data;
  }

  async withdrawApplication(applicationId: string) {
    const response = await this.api.post(`/applications/${applicationId}/withdraw`);
    return response.data;
  }

  async getApplicationsForJob(jobId: string, page = 0, size = 20) {
    const response = await this.api.get(`/applications/job/${jobId}`, {
      params: { page, size },
    });
    return response.data;
  }

  async updateApplicationStatus(applicationId: string, status: string) {
    const response = await this.api.patch(`/applications/${applicationId}/status`, {
      status,
    });
    return response.data;
  }
}

export default new ApiService();

