import React, { useContext } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { MyUserContext } from '../configs/Context';
import { authApis, endpoints } from '../configs/Apis'; 
import logo from './logo.png';

export const Header = () => {
    const [user, dispatch] = useContext(MyUserContext);
    const navigate = useNavigate();

    if (!user) {
        return null;
    }

    const handleLogout = async (e) => {
        e.preventDefault();
        
        try {
            await authApis().delete(endpoints['logout'] || '/api/auth/session');
            localStorage.removeItem('user');
        } catch (error) {
            console.error("Lỗi khi gọi API đăng xuất:", error);
        } finally {
            dispatch({ type: "LOGOUT" });
            navigate('/login');
        }
    };

    const initials = user?.name 
        ? user.name.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase() 
        : '?';

    return (
        <div className="gd-nav">
            <div className="gd-nav-inner">
                <Link to="/projects" className="gd-nav-logo">
                    <img src={logo} alt="Gradion" />
                </Link>
                
                <div className="gd-nav-links">
                    <Link to="/projects">Projects</Link>
                </div>
                
                <div className="gd-nav-user">
                    <div className="gd-nav-avatar">{initials}</div>
                    {user?.name || 'Default User'}
                    
                    {/* Sửa 3: Gọi hàm handleLogout vào onClick */}
                    <a href="#logout" onClick={handleLogout}>
                        Sign out
                    </a>
                </div>
            </div>
        </div>
    );
};

export const Footer = () => {
    return (
        <footer className="app-footer">
            <span className="gd-signature">
                GRADION <b>|</b> Scaling Business
            </span>
        </footer>
    );
};