import axios from "axios";
import cookies from 'react-cookies'

export const endpoints = {
    //auth
    'login': '/auth/token',
    'register': '/register',
    'current-user': '/users/my-info',

    //project
    'projects': "/projects",
}

export const authApis = () => {
    let token = cookies.load('token');

    return axios.create({
        baseURL: "http://localhost:8080/book-illustrator/",
        headers: {
            'Authorization': token ? `Bearer ${token}` : ""
        }
    })
}

export default axios.create({
    baseURL: "http://localhost:8080/book-illustrator/"
})