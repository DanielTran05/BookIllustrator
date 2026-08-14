import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import Login from '../../screens/auth/Login';
import { MyUserContext } from '../../configs/Context';
import { authApis, endpoints } from '../../configs/Apis';

jest.mock('../../configs/Apis', () => ({
    authApis: jest.fn(),
    endpoints: {
        login: '/api/users/login'
    }
}));

describe('Login Component', () => {
    const mockDispatch = jest.fn();
    const mockPost = jest.fn();

    beforeEach(() => {
        jest.clearAllMocks();
        localStorage.clear();

        // authApis() phải trả về axios instance giả
        authApis.mockReturnValue({
            post: mockPost
        });
    });

    const renderLogin = () => {
        render(
            <MyUserContext.Provider value={[null, mockDispatch]}>
                <BrowserRouter>
                    <Login />
                </BrowserRouter>
            </MyUserContext.Provider>
        );
    };

    test('renders login form with exact UI labels', () => {
        renderLogin();

        expect(
            screen.getByLabelText(/Full name/i)
        ).toBeInTheDocument();

        expect(
            screen.getByLabelText(/Email/i)
        ).toBeInTheDocument();

        expect(
            screen.getByRole('button', { name: /Continue/i })
        ).toBeInTheDocument();
    });

    test('shows validation error when submitting empty name', async () => {
        renderLogin();

        fireEvent.click(
            screen.getByRole('button', { name: /Continue/i })
        );

        expect(
            await screen.findByText('Vui lòng nhập tên của bạn.')
        ).toBeInTheDocument();

        expect(mockPost).not.toHaveBeenCalled();
    });

    test('handles successful login and saves session to localStorage', async () => {
        const mockUserData = {
            id: 1,
            name: 'Mira Hassan',
            email: 'mira@example.com'
        };

        mockPost.mockResolvedValueOnce({
            data: mockUserData
        });

        renderLogin();

        fireEvent.change(
            screen.getByLabelText(/Full name/i),
            {
                target: {
                    value: 'Mira Hassan'
                }
            }
        );

        fireEvent.change(
            screen.getByLabelText(/Email/i),
            {
                target: {
                    value: 'mira@example.com'
                }
            }
        );

        fireEvent.click(
            screen.getByRole('button', { name: /Continue/i })
        );

        await waitFor(() => {
            expect(mockPost).toHaveBeenCalledWith(
                endpoints.login,
                {
                    name: 'Mira Hassan',
                    email: 'mira@example.com'
                }
            );
        });

        expect(localStorage.getItem('user'))
            .toEqual(JSON.stringify(mockUserData));

        expect(mockDispatch).toHaveBeenCalledWith({
            type: 'LOGIN',
            payload: mockUserData
        });
    });

    test('shows API error when login fails', async () => {
        mockPost.mockRejectedValueOnce(
            new Error('Network error')
        );

        renderLogin();

        fireEvent.change(
            screen.getByLabelText(/Full name/i),
            {
                target: {
                    value: 'Mira Hassan'
                }
            }
        );

        fireEvent.change(
            screen.getByLabelText(/Email/i),
            {
                target: {
                    value: 'mira@example.com'
                }
            }
        );

        fireEvent.click(
            screen.getByRole('button', { name: /Continue/i })
        );

        expect(
            await screen.findByText(
                'Đăng nhập thất bại. Vui lòng kiểm tra lại kết nối.'
            )
        ).toBeInTheDocument();

        expect(mockDispatch).not.toHaveBeenCalled();

        expect(localStorage.getItem('user'))
            .toBeNull();
    });
});