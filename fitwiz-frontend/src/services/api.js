import axios from "axios";

const API_URL = 'http://localhost:8084/api';

const api = axios.create({
    baseURL:API_URL
});

let accessToken = null;

export const setAccessToken = (token) => {
    accessToken = token || null;
};

api.interceptors.request.use((config) => {
    if (accessToken) {
        config.headers.Authorization = `Bearer ${accessToken}`;
    }

    return config;
});

export const getActivities = () => api.get('/activities');
export const addActivity = (activity) => api.post('/activities', activity);
export const getActivity = (id) => api.get(`/activities/${id}`);
export const getActivityRecommendation = (id) => api.get(`/recommendations/activity/${id}`);
export const retryActivityRecommendation = (id) => api.post(`/recommendations/activity/${id}/retry`);
