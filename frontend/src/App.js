import React, { useState } from 'react';
import UserList from './components/UserList';
import UserForm from './components/UserForm';
import Counter from './components/Counter';
import ScrollListener from './components/ScrollListener';
import './App.css';

function App() {
  const [showScroll, setShowScroll] = useState(false);

  return (
    <div className="app">
      <h1>Bug Demo Application</h1>
      
      <div className="section">
        <h2>1. 用户管理（包含无限请求BUG）</h2>
        <UserForm />
        <UserList />
      </div>

      <div className="section">
        <h2>2. 计数器（包含闭包陷阱BUG）</h2>
        <Counter />
      </div>

      <div className="section">
        <h2>3. 滚动监听（包含内存泄漏BUG）</h2>
        <button onClick={() => setShowScroll(!showScroll)}>
          {showScroll ? '隐藏' : '显示'}滚动组件
        </button>
        {showScroll && <ScrollListener />}
      </div>

      <div className="debug-info">
        <p>提示：请打开浏览器控制台观察BUG现象</p>
      </div>
    </div>
  );
}

export default App;
