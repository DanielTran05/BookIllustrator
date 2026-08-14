import axios from "axios";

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
        baseURL: "http://localhost:8080/book-illustrator/",
        withCredentials: true 
    });
}

export default axios.create({
    baseURL: "http://localhost:8080/book-illustrator/",
    withCredentials: true
});