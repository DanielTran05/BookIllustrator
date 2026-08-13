import React from 'react';
import { Link } from 'react-router-dom';

export const Header = ({ user }) => {
  // Lấy 2 chữ cái đầu của tên để làm Avatar, nếu không có tên thì để dấu ?
  const initials = user?.name 
    ? user.name.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase() 
    : '?';

  return (
    <div className="gd-nav">
      <div className="gd-nav-inner">
        <Link to="/projects" className="gd-nav-logo">
          <img src="/src/components/logo.png" alt="Gradion" />
        </Link>
        
        <div className="gd-nav-links">
          <Link to="/projects">Projects</Link>
        </div>
        
        <div className="gd-nav-user">
          <div className="gd-nav-avatar">{initials}</div>
          {user?.name || 'Default User'}
          <a href="#logout" onClick={(e) => { e.preventDefault(); alert('Sign out clicked!'); }}>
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