import React, { useState } from 'react';

function Counter() {
  const [count, setCount] = useState(0);

  const handleDelayedIncrement = () => {
    setTimeout(() => {
      setCount(prevCount => {
        const newCount = prevCount + 1;
        console.log('当前count值:', newCount);
        return newCount;
      });
    }, 1000);
  };

  const handleQuickIncrement = () => {
    setCount(count + 1);
  };

  return (
    <div>
      <div className="counter-display">计数: {count}</div>
      <button onClick={handleQuickIncrement}>立即+1</button>
      <button onClick={handleDelayedIncrement}>延迟1秒+1</button>
      <p>提示：快速连续点击"延迟+1"按钮多次，观察结果与预期是否一致</p>
    </div>
  );
}

export default Counter;
