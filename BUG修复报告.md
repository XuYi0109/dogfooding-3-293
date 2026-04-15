# BUG修复报告

## 修复概述

本次修复共解决了6个BUG，包括3个前端BUG和3个后端BUG。

---

## 前端BUG修复

### 1. Counter.js - useState闭包陷阱

**问题位置**: `frontend/src/components/Counter.js:6-11`

**问题描述**:
在 `handleDelayedIncrement` 函数中，setTimeout 回调函数直接使用 `count` 状态变量。由于JavaScript闭包特性，setTimeout捕获的是创建回调时的`count`值快照，而非执行时的最新值。快速连续点击"延迟1秒+1"按钮时，多次点击产生的回调都引用同一个`count`值，导致最终计数结果不正确。

**修复前代码**:
```javascript
const handleDelayedIncrement = () => {
  setTimeout(() => {
    setCount(count + 1);
    console.log('当前count值:', count);
  }, 1000);
};
```

**修复方案**:
使用 useState 的函数式更新形式，通过 `prevCount => prevCount + 1` 获取最新的状态值。

**修复后代码**:
```javascript
const handleDelayedIncrement = () => {
  setTimeout(() => {
    setCount(prevCount => {
      const newCount = prevCount + 1;
      console.log('当前count值:', newCount);
      return newCount;
    });
  }, 1000);
};
```

---

### 2. UserList.js - useEffect无限请求

**问题位置**: `frontend/src/components/UserList.js:8-24`

**问题描述**:
useEffect 的依赖数组中包含 `users`，但在 useEffect 内部又调用 `setUsers(usersRes.data)` 更新 `users` 状态。状态更新触发组件重新渲染，重新渲染又执行 useEffect，形成无限循环请求。

**修复前代码**:
```javascript
useEffect(() => {
  const fetchData = async () => {
    // ... 数据请求逻辑
    setUsers(usersRes.data);
  };
  fetchData();
}, [users]);  // 错误：users作为依赖
```

**修复方案**:
将依赖数组改为空数组 `[]`，使 useEffect 只在组件挂载时执行一次。

**修复后代码**:
```javascript
useEffect(() => {
  const fetchData = async () => {
    // ... 数据请求逻辑
    setUsers(usersRes.data);
  };
  fetchData();
}, []);  // 正确：仅挂载时执行一次
```

---

### 3. ScrollListener.js - 事件监听器未清理导致内存泄漏

**问题位置**: `frontend/src/components/ScrollListener.js:7-17`

**问题描述**:
在 useEffect 中添加了 `window.addEventListener('scroll', handleScroll)`，但没有返回清理函数。当组件卸载时，scroll事件监听器没有被移除，导致：
- 内存泄漏：handleScroll闭包引用组件状态，无法被GC回收
- 多次挂载组件后，滚动会触发多个事件处理器

**修复前代码**:
```javascript
useEffect(() => {
  setMountCount(prev => prev + 1);
  
  const handleScroll = () => {
    console.log('滚动事件触发次数:', mountCount, '位置:', window.scrollY);
    setScrollY(window.scrollY);
  };

  window.addEventListener('scroll', handleScroll);
  // 缺少清理函数
}, []);
```

**修复方案**:
1. 在 useEffect 返回函数中调用 `removeEventListener` 移除监听器
2. 同时修复 `mountCount` 的闭包陷阱问题

**修复后代码**:
```javascript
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
```

---

## 后端BUG修复

### 4. UserService.java - 除数为零异常

**问题位置**: `backend/src/main/java/com/example/bugdemo/service/UserService.java:31`

**问题描述**:
在 `calculateAverageAge()` 方法中，直接使用 `userList.size()` 作为除数。当用户列表为空时，`userList.size()` 为0，抛出 `ArithmeticException: / by zero` 异常。

**修复前代码**:
```java
public int calculateAverageAge() {
    int totalAge = 0;
    for (User user : userList) {
        totalAge += user.getAge();
    }
    return totalAge / userList.size();  // 可能除以零
}
```

**修复方案**:
在进行除法运算前先判断集合是否为空，为空时返回0。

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

---

### 5. UserService.java - 多线程并发安全问题

**问题位置**: `backend/src/main/java/com/example/bugdemo/service/UserService.java:34-51`

**问题描述**:
`userList` 使用 `ArrayList`，这不是线程安全的集合。在 `addUsersConcurrently` 方法中，多个线程同时调用 `userList.add(user)` 可能导致：
- 数据丢失
- 数组越界异常
- 最终元素数量不正确

**修复前代码**:
```java
private final List<User> userList = new ArrayList<>();  // 非线程安全
```

**修复方案**:
使用 `Collections.synchronizedList()` 包装 ArrayList，创建线程安全的集合。

**修复后代码**:
```java
import java.util.Collections;
// ...
private final List<User> userList = Collections.synchronizedList(new ArrayList<>());
```

---

### 6. UserService.java - 静态集合内存泄漏

**问题位置**: `backend/src/main/java/com/example/bugdemo/service/UserService.java:12,67-74`

**问题描述**:
1. `userCache` 使用 `static` 修饰符：静态集合的生命周期与JVM一致，而不是与Spring Bean生命周期一致
2. 缺少缓存清理机制：`processLargeData` 不断向 userCache 添加数据但从不清理
3. 无容量限制：List无限增长最终导致OOM
4. Spring默认单例模式下，static 集合容易被忽视并导致持续内存增长

**修复前代码**:
```java
private static final List<User> userCache = new ArrayList<>();

public void processLargeData(int count) {
    for (int i = 0; i < count; i++) {
        User user = new User();
        userCache.add(user);  // 无限添加，永不清理
    }
}
// 无容量限制，无清理机制
```

**修复方案**:
1. 移除 `static` 修饰符，使缓存与Bean实例生命周期一致
2. 采用LRU（Least Recently Used缓存策略，自动淘汰最久未使用的条目
3. 设置最大缓存容量（1000条），防止无限增长
4. `processLargeData` 处理前先清理旧数据
5. 使用线程安全的缓存实现
6. 优化 `getUserById` 优先从缓存查询，命中后直接返回

**修复后代码**:
```java
// 移除static，使用LRU缓存，设置最大容量
private static final int MAX_CACHE_SIZE = 1000;

// 使用LinkedHashMap实现LRU缓存，超过容量自动淘汰
private final Map<Long, User> userCache = Collections.synchronizedMap(
    new LinkedHashMap<Long, User>(MAX_CACHE_SIZE, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, User> eldest) {
            return size() > MAX_CACHE_SIZE;
        }
    });

// 处理大数据前先清理缓存
public void processLargeData(int count) {
    userCache.clear();  // 处理前清理
    for (int i = 0; i < count; i++) {
        User user = new User();
        userCache.put(user.getId(), user);
    }
}

// 手动清理接口
public void clearCache() {
    userCache.clear();
}

// 查询优先使用缓存
public User getUserById(Long id) {
    User cachedUser = userCache.get(id);
    if (cachedUser != null) {
        return cachedUser;
    }
    // 查询数据库...
}
```

---

## 修复验证清单

| BUG类型 | 修复文件 | 修复验证点 |
|---------|---------|-----------|
| 闭包陷阱 | Counter.js | 快速连续点击延迟+1按钮，计数结果正确 |
| 无限请求 | UserList.js | 控制台只输出一次"正在请求用户数据" |
| 内存泄漏 | ScrollListener.js | 多次挂载/卸载组件，滚动时事件触发次数正确 |
| 除零异常 | UserService.java | 空用户列表计算平均年龄不抛异常 |
| 并发安全 | UserService.java | 多线程添加用户不丢失数据 |
| 静态泄漏 | UserService.java | 缓存可清理，LRU自动淘汰，有容量限制 |

