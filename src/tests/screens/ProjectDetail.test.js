import React from 'react';
import { render, screen, waitFor, fireEvent } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import ProjectDetail from '../../screens/ProjectDetail';
import Apis, { endpoints } from '../../configs/Apis';

// Mock hàm default export của Apis.js
jest.mock('../../configs/Apis', () => ({
    __esModule: true,
    default: {
        get: jest.fn(),
        post: jest.fn(),
    },
    endpoints: {
        projects: '/projects',
    },
}));

const mockProjectData = {
    id: 13,
    title: 'Hoa vang co xanh - Nguyen Nhat Anh',
    createdAt: '2026-08-14T00:00:00Z',
    status: 'IN_PROGRESS',
    bookText: 'Nội dung truyện Hoa vàng trên cỏ xanh...',
    steps: [
        { type: 'STYLE', status: 'SUCCEEDED' },
        { type: 'CHARACTERS', status: 'PENDING' }
    ]
};

describe('ProjectDetail Component', () => {
    beforeEach(() => {
        jest.clearAllMocks();
    });

    const renderComponent = () => {
        // Dùng MemoryRouter để giả lập đang ở URL /projects/13
        return render(
            <MemoryRouter initialEntries={['/projects/13']}>
                <Routes>
                    <Route path="/projects/:id" element={<ProjectDetail />} />
                </Routes>
            </MemoryRouter>
        );
    };

    test('shows loading spinner initially, then loads project data', async () => {
        Apis.get.mockResolvedValueOnce({ data: mockProjectData });
        
        const { container } = renderComponent();
        
        // Kiểm tra đúng class spinner dòng 88
        expect(container.querySelector('.spinner')).toBeInTheDocument();

        // Chờ API trả dữ liệu về và hiển thị tiêu đề dự án
        expect(await screen.findByText('Hoa vang co xanh - Nguyen Nhat Anh')).toBeInTheDocument();
        expect(Apis.get).toHaveBeenCalledWith('/projects/13');
    });

    test('displays API error state if fetch fails', async () => {
        Apis.get.mockRejectedValueOnce(new Error('Fetch failed'));
        renderComponent();
        // Bắt lỗi theo text tại dòng 89
        expect(await screen.findByText('Không thể tải thông tin dự án.')).toBeInTheDocument();
    });

    test('restores persisted backend state correctly (STYLE = SUCCEEDED, CHARACTERS = PENDING)', async () => {
        Apis.get.mockResolvedValueOnce({ data: mockProjectData });
        renderComponent();

        await waitFor(() => {
            expect(screen.getByText('Hoa vang co xanh - Nguyen Nhat Anh')).toBeInTheDocument();
        });

        expect(
            screen.getByText(/Ready for the next step:/i)
        ).toBeInTheDocument();

        expect(
            screen.getByText('Characters', { selector: '.lbl' })
        ).toBeInTheDocument();

        expect(
            screen.getByRole('button', {
                name: /Generate Characters/i
            })
        ).toBeInTheDocument();
        
        // Check nút bấm gọi hàm Generate Characters (Dòng 173)
        expect(screen.getByRole('button', { name: /Generate Characters/i })).toBeInTheDocument();
    });

    test('shows "Regenerate" button text when current step is FAILED', async () => {
        const failedProjectData = {
            ...mockProjectData,
            steps: [
                { type: 'STYLE', status: 'FAILED' }
            ]
        };
        Apis.get.mockResolvedValueOnce({ data: failedProjectData });
        renderComponent();

        // Nút sẽ đổi thành chữ "Regenerate Style" (Dòng 171)
        expect(await screen.findByRole('button', { name: /Regenerate Style/i })).toBeInTheDocument();
    });

    test('calls POST generation API when button is clicked', async () => {
        // GET cho lần render đầu, và GET lần 2 sau khi POST thành công (Dòng 81)
        Apis.get.mockResolvedValue({ data: mockProjectData }); 
        Apis.post.mockResolvedValueOnce({ data: {} });

        renderComponent();

        const btn = await screen.findByRole('button', { name: /Generate Characters/i });
        fireEvent.click(btn);

        await waitFor(() => {
            // Kiểm tra Endpoint post bắn đi chính xác (Dòng 78)
            expect(Apis.post).toHaveBeenCalledWith('/projects/13/steps/CHARACTERS/generate', {});
        });
    });

    test('displays DONE text and removes generate buttons for completed project', async () => {
        const doneProjectData = {
            ...mockProjectData,
            status: 'DONE',
            steps: [{ type: 'STYLE', status: 'SUCCEEDED' }]
        };
        Apis.get.mockResolvedValueOnce({ data: doneProjectData });
        renderComponent();

        // Bắt text thông báo hoàn thành (Dòng 137)
        expect(await screen.findByText(/All steps complete — nothing left to generate./i)).toBeInTheDocument();
        
        // Nút bấm không còn xuất hiện
        const btn = screen.queryByRole('button', { name: /Generate/i });
        expect(btn).not.toBeInTheDocument(); 
    });
});