import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { MyUserContext } from '../../configs/Context';
import { authApis, endpoints } from '../../configs/Apis'; // Trỏ đúng đường dẫn
import './Login.css'

const Login = () => {
    const [name, setName] = useState('');
    const [email, setEmail] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    
    const [, dispatch] = useContext(MyUserContext);
    const navigate = useNavigate();

    const validateEmail = (email) => {
        const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return regex.test(email);
    };

    const handleLogin = async (e) => {
        e.preventDefault();
        setError('');

        if (!name.trim()) {
            setError("Vui lòng nhập tên của bạn.");
            return;
        }

        if (!validateEmail(email)) {
            setError("Email không đúng định dạng.");
            return;
        }

        setLoading(true);
        try {
            // GỌI API LOGIN
            const response = await authApis().post(endpoints['login'], {
                name: name.trim(),
                email: email.trim()
            });

            localStorage.setItem('user', JSON.stringify(response.data));

            // CẬP NHẬT CONTEXT
            dispatch({
                type: "LOGIN",
                payload: response.data
            });

            // CHUYỂN HƯỚNG VỀ TRANG CHỦ DỰ ÁN
            navigate('/');
            
        } catch (err) {
            console.error(err);
            setError("Đăng nhập thất bại. Vui lòng kiểm tra lại kết nối.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-container">
            <div className="login-card">
                {/* Thay src bằng đường dẫn ảnh logo Gradion thật của dự án */}
                <img 
                    src="/gradion-logo.png" 
                    alt="Gradion" 
                    className="login-logo"
                    onError={(e) => {
                        // Fallback text nếu không tìm thấy ảnh
                        e.target.style.display = 'none';
                        e.target.insertAdjacentHTML('afterend', '<h2 style="color:#ff6b00;font-weight:bold;margin-bottom:20px;">GRADION</h2>');
                    }}
                />
                
                <h1 className="login-title">Book Illustration Studio</h1>
                <p className="login-subtitle">
                    Enter your details to start or resume an illustration project.
                </p>
                
                {error && <div style={{color: 'red', fontSize: '14px', marginBottom: '15px'}}>{error}</div>}
                
                <form onSubmit={handleLogin}>
                    <div className="form-group">
                        <label className="form-label" htmlFor="fullName">
                            Full name <span className="required-asterisk">*</span>
                        </label>
                        <input 
                            type="text" 
                            id="fullName"
                            className="form-control" 
                            placeholder="Mira Hassan"
                            value={name}
                            onChange={(e) => setName(e.target.value)}
                            disabled={loading}
                            required 
                        />
                    </div>
                    
                    <div className="form-group">
                        <label className="form-label" htmlFor="email">
                            Email <span className="required-asterisk">*</span>
                        </label>
                        <input 
                            type="email" 
                            id="email"
                            className="form-control" 
                            placeholder="mira@example.com"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            disabled={loading}
                            required 
                        />
                    </div>
                    
                    <button 
                        type="submit" 
                        className="btn-continue"
                        disabled={loading}
                    >
                        {loading ? 'Processing...' : 'Continue'} <span>&rarr;</span>
                    </button>
                </form>
                
                <p className="login-footer">
                    No password — this is a lightweight identity check. Using an email that already has projects resumes them exactly where you left off.
                </p>
            </div>
        </div>
    );
};

export default Login;