import React, { useState } from 'react';
import axios from 'axios';

function UserForm() {
  const [formData, setFormData] = useState({
    username: '',
    email: '',
    age: ''
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await axios.post('http://localhost:8080/api/users', {
        ...formData,
        age: parseInt(formData.age)
      });
      setFormData({ username: '', email: '', age: '' });
    } catch (error) {
      console.error('添加用户失败:', error);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <input
        type="text"
        placeholder="用户名"
        value={formData.username}
        onChange={(e) => setFormData({...formData, username: e.target.value})}
      />
      <input
        type="email"
        placeholder="邮箱"
        value={formData.email}
        onChange={(e) => setFormData({...formData, email: e.target.value})}
      />
      <input
        type="number"
        placeholder="年龄"
        value={formData.age}
        onChange={(e) => setFormData({...formData, age: e.target.value})}
      />
      <button type="submit">添加用户</button>
    </form>
  );
}

export default UserForm;
