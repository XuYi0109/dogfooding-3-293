import React, { useState, useEffect } from 'react';
import axios from 'axios';

function UserList() {
  const [users, setUsers] = useState([]);
  const [averageAge, setAverageAge] = useState(0);

  useEffect(() => {
    const fetchData = async () => {
      console.log('正在请求用户数据...');
      
      const usersRes = await axios.get('http://localhost:8080/api/users');
      setUsers(usersRes.data);

      try {
        const ageRes = await axios.get('http://localhost:8080/api/users/average-age');
        setAverageAge(ageRes.data.averageAge);
      } catch (error) {
        console.log('计算平均年龄出错:', error);
      }
    };

    fetchData();
  }, [users]);

  return (
    <div>
      <h3>用户列表 ({users.length}人)</h3>
      <p>平均年龄: {averageAge}</p>
      {users.map((user, index) => (
        <div key={index} className="user-item">
          {user.username} - {user.email} - {user.age}岁
        </div>
      ))}
    </div>
  );
}

export default UserList;
