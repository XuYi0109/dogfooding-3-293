# BUG修复报告

## 一、前端BUG修复

### 1. useState闭包陷阱

**文件位置**: `frontend/src/components/Counter.js`

**问题描述**:
在`handleDelayedIncrement`函数中，`setTimeout`回调使用了`count`变量。由于JavaScript闭包特性，回调函数捕获的是创建时的`count`值，而不是执行时的最新值。当用户快速连续点击"延迟+1"按钮时，每次点击都会捕获相同的旧值，导致计数器不会正确累加。

**修复前代码**:
```javascript
const handleDelayedIncrement = () => {
  setTimeout(() => {
    setCount(count + 1);
    console.log('当前count值:', count);
  }, 1000);
};
```

**修复后代码**:
```javascript
const handleDelayedIncrement = () => {
  setTimeout(() => {
    setCount(prev => {
      console.log('当前count值:', prev);
      return prev + 1;
    });
  }, 1000);
};
```

**修复方案**:
使用`setCount`的函数形式，接收前一个状态值`prev`作为参数，确保每次更新都基于最新的状态值。

---

### 2. useEffect无限请求

**文件位置**: `frontend/src/components/UserList.js`

**问题描述**:
`useEffect`的依赖数组中包含了`users`状态，而`fetchData`函数内部又会调用`setUsers`更新`users`状态，这导致了无限循环：请求数据 → 更新users → 触发useEffect → 再次请求。

**修复前代码**:
```javascript
useEffect(() => {
  const fetchData = async () => {
    // ...fetch logic
    setUsers(usersRes.data);
    // ...
  };
  fetchData();
}, [users]); // users作为依赖导致无限循环
```

**修复后代码**:
```javascript
useEffect(() => {
  const fetchData = async () => {
    // ...fetch logic
    setUsers(usersRes.data);
    // ...
  };
  fetchData();
}, []); // 空依赖数组，只在组件挂载时执行一次
```

**修复方案**:
将依赖数组改为空数组`[]`，使`useEffect`只在组件挂载时执行一次，避免无限循环。

---

### 3. 事件监听器未清理内存泄漏

**文件位置**: `frontend/src/components/ScrollListener.js`

**问题描述**:
在`useEffect`中添加了`scroll`事件监听器，但没有在组件卸载时移除该监听器。当组件多次挂载/卸载后，会累积多个事件监听器，导致内存泄漏和性能问题。

**修复前代码**:
```javascript
useEffect(() => {
  const handleScroll = () => {
    setScrollY(window.scrollY);
  };
  window.addEventListener('scroll', handleScroll);
}, []);
```

**修复后代码**:
```javascript
useEffect(() => {
  const handleScroll = () => {
    setScrollY(window.scrollY);
  };
  window.addEventListener('scroll', handleScroll);
  
  return () => {
    window.removeEventListener('scroll', handleScroll);
  };
}, []);
```

**修复方案**:
在`useEffect`中返回一个清理函数，在组件卸载时调用`removeEventListener`移除事件监听器，防止内存泄漏。

---

## 二、后端BUG修复

### 4. 除数为零异常

**文件位置**: `backend/src/main/java/com/example/bugdemo/service/UserService.java:25`

**问题描述**:
`calculateAverageAge`方法在计算平均年龄时，如果`userList`为空，除以`userList.size()`（即0）会抛出`ArithmeticException`异常。

**修复前代码**:
```java
public int calculateAverageAge() {
    int totalAge = 0;
    for (User user : userList) {
        totalAge += user.getAge();
    }
    return totalAge / userList.size(); // 当userList为空时，除以0
}
```

**修复后代码**:
```java
public int calculateAverageAge() {
    if (userList.isEmpty()) {
        return 0;
    }
    int totalAge = 0;
    for (User user : userList) {
        totalAge += user.getAge();
    }
    return totalAge / userList.size();
}
```

**修复方案**:
在计算前检查列表是否为空，如果为空则直接返回0，避免除零异常。

---

### 5. 多线程并发安全问题

**文件位置**: `backend/src/main/java/com/example/bugdemo/service/UserService.java:30`

**问题描述**:
`userList`使用`ArrayList`，而`ArrayList`不是线程安全的。在`addUsersConcurrently`方法中，多个线程同时向`userList`添加元素，可能导致数据丢失、数组越界异常或数据不一致等问题。

**修复前代码**:
```java
private final List<User> userList = new ArrayList<>();
```

**修复后代码**:
```java
private final List<User> userList = new CopyOnWriteArrayList<>();
```

**修复方案**:
将`ArrayList`替换为`CopyOnWriteArrayList`，这是Java并发包中提供的线程安全List实现，适合读多写少的场景，确保多线程环境下的数据安全。

---

### 6. 静态集合内存泄漏

**文件位置**: `backend/src/main/java/com/example/bugdemo/service/UserService.java:47`

**问题描述**:
`userCache`是一个静态的`ArrayList`，会无限增长。在`processLargeData`方法中，大量用户对象被添加到缓存中，但永远不会被移除，导致内存泄漏。静态集合的生命周期与类相同，会一直占用内存直到应用结束。

**修复前代码**:
```java
private static final List<User> userCache = new ArrayList<>();
```

**修复后代码**:
```java
private static final int MAX_CACHE_SIZE = 1000;
private static final Map<Long, User> userCache = new LinkedHashMap<Long, User>(MAX_CACHE_SIZE, 0.75f, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<Long, User> eldest) {
        return size() > MAX_CACHE_SIZE;
    }
};
```

**修复方案**:
1. 使用`LinkedHashMap`替代`ArrayList`，并重写`removeEldestEntry`方法实现LRU（最近最少使用）缓存策略
2. 设置最大缓存大小为1000，当缓存超过该大小时，自动移除最老的条目
3. 将`add()`方法改为`put()`方法，以用户ID作为键存储

---

## 三、修复总结

| 序号 | BUG类型 | 文件 | 修复方式 |
|------|---------|------|----------|
| 1 | useState闭包陷阱 | Counter.js | 使用setState函数形式 |
| 2 | useEffect无限请求 | UserList.js | 移除不必要的依赖项 |
| 3 | 事件监听器内存泄漏 | ScrollListener.js | 添加清理函数 |
| 4 | 除数为零异常 | UserService.java:25 | 添加空列表检查 |
| 5 | 多线程并发安全 | UserService.java:30 | 使用CopyOnWriteArrayList |
| 6 | 静态集合内存泄漏 | UserService.java:47 | 使用LRU缓存策略 |
