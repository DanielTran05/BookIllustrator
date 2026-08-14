import axios from "axios";

const SERVER_URL = process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080/book-illustrator';

export const endpoints = {
    // auth
    'login': '/api/auth/session',
    'current-user': '/auth/me',
    'logout': '/api/auth/session',

    // project
    'projects': "/projects",
}

// Bật withCredentials để trình duyệt TỰ ĐỘNG gửi Session Cookie
export const authApis = () => {
    return axios.create({
        baseURL: SERVER_URL,
        withCredentials: true 
    });
}

export default axios.create({
    baseURL: SERVER_URL,
    withCredentials: true
});