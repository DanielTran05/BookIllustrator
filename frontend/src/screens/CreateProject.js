import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Apis, { endpoints } from '../configs/Apis';

const CreateProject = () => {
  const [title, setTitle] = useState('');
  const [bookText, setBookText] = useState('');
  const [fileName, setFileName] = useState('');
  const [error, setError] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const navigate = useNavigate();

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (!file) return;

    if (file.type !== 'text/plain') {
      setError('Vui lòng chỉ chọn file văn bản (.txt)');
      return;
    }

    setFileName(file.name);
    setError(null);

    const reader = new FileReader();
    reader.onload = (event) => {
      setBookText(event.target.result);
    };
    
    reader.onerror = () => {
      setError('Có lỗi xảy ra khi đọc file.');
    };

    // Bắt đầu đọc file dưới dạng Text
    reader.readAsText(file);
  };

  // Hàm gọi API lưu Project
  const handleSubmit = async () => {
    if (!title.trim() || !bookText.trim()) {
      setError('Give the project a title and provide the book text (paste or upload).');
      return;
    }

    setError(null);
    setIsSubmitting(true);

    try {
      // Dùng Axios gọi POST đến /projects
      const response = await Apis.post(endpoints['projects'], {
        title: title,
        bookText: bookText
      });

      // Nếu thành công, Axios trả dữ liệu trong response.data
      const newProject = response.data;
      
      // Chuyển hướng sang màn hình Detail của project vừa tạo
      navigate(`/projects/${newProject.id}`);
    } catch (err) {
      console.error("Lỗi tạo project:", err);
      setError(
        err.response?.data?.message || 
        'Lỗi hệ thống khi tạo dự án. Vui lòng thử lại sau!'
      );
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="app-body narrow">
      <button 
        className="back-link" 
        style={{ background: 'none', border: 'none', padding: 0 }} 
        onClick={() => navigate('/projects')}
      >
        ← Back to projects
      </button>
      
      <h3 style={{ fontSize: '20px' }}>Start a new illustration project</h3>
      <p className="meta" style={{ marginBottom: '20px' }}>
        Give it a title, then paste the book's text or upload a .txt file.
      </p>

      {/* Input Title */}
      <div className="gd-field">
        <label htmlFor="f-title">Project title <span className="req">*</span></label>
        <input 
          id="f-title" 
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          placeholder="e.g. The Wind in the Willows — cottage-core" 
        />
      </div>

      {/* Upload File & Textarea */}
      <div className="gd-field" style={{ marginTop: '16px' }}>
        <label htmlFor="book-textarea">Book text <span className="req">*</span></label>
        
        {/* Dropzone nhại lại file HTML gốc */}
        <div 
          className={`dropzone ${fileName ? 'has-file' : ''}`} 
          onClick={() => document.getElementById('file-input').click()}
        >
          <div style={{ fontSize: '13px', fontWeight: 600, color: 'var(--grad-ink)' }}>
            {fileName ? `✓ ${fileName} loaded` : 'Click to choose a .txt file'}
          </div>
          <div className="hint">Plain text only · used once as context for every step below</div>
        </div>
        
        <input 
          type="file" 
          id="file-input" 
          accept=".txt" 
          style={{ display: 'none' }} 
          onChange={handleFileChange} 
        />
        
        <div className="divider-or">or paste text</div>
        
        <textarea 
          id="book-textarea" 
          rows="5" 
          value={bookText}
          onChange={(e) => setBookText(e.target.value)}
          placeholder="Once upon a time, in a small burrow by the river..."
        />
      </div>

      {/* Hiển thị lỗi */}
      {error && (
        <div className="gd-field err">
          {error}
        </div>
      )}

      {/* Nút Submit */}
        <button 
        className="gd-btn gd-btn-primary" 
        style={{ 
            width: '100%', 
            display: 'flex', 
            justifyContent: 'center', 
            alignItems: 'center', 
            marginTop: '20px' 
        }} 
        onClick={handleSubmit}
        disabled={isSubmitting}
        >
        {isSubmitting ? (
            <>
            Creating... 
            <span className="spinner" style={{ width: '14px', height: '14px', borderWidth: '2px', marginLeft: '8px' }}></span>
            </>
        ) : (
            <>
            Create project <span className="gd-arrow" style={{ marginLeft: '6px' }}>→</span>
            </>
        )}
        </button>
    </div>
  );
};

export default CreateProject;