import React, { useEffect, useState } from 'react';

function ScrollListener() {
  const [scrollY, setScrollY] = useState(0);
  const [mountCount, setMountCount] = useState(0);

  useEffect(() => {
    let currentMountCount;
    setMountCount(prev => {
      currentMountCount = prev + 1;
      return currentMountCount;
    });
    
    const handleScroll = () => {
      console.log('滚动事件触发次数:', currentMountCount, '位置:', window.scrollY);
      setScrollY(window.scrollY);
    };

    window.addEventListener('scroll', handleScroll);

    return () => {
      window.removeEventListener('scroll', handleScroll);
    };
  }, []);

  return (
    <div style={{ height: '200px', overflow: 'auto', border: '1px solid #ddd', padding: '10px' }}>
      <h4>滚动监听组件</h4>
      <p>当前滚动位置: {scrollY}px</p>
      <p>组件已挂载: {mountCount} 次</p>
      <p>提示：多次显示/隐藏该组件，然后滚动页面，观察控制台中事件触发次数</p>
      <div style={{ height: '500px' }}>滚动测试区域</div>
    </div>
  );
}

export default ScrollListener;
