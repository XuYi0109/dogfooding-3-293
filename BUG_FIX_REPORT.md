# BUG修复报告

## 修复日期
2026-04-15

---

## 一、前端BUG修复

### 1. useState闭包陷阱

**文件位置**: [frontend/src/components/Counter.js](file:///h:/Task1/dogfooding-3-293/dogfooding-3-293/frontend/src/components/Counter.js)

**问题描述**:
在 `handleDelayedIncrement` 函数中使用了 `setTimeout`，在延迟执行时访问的 `count` 值是创建闭包时的旧值，而不是最新的状态值。这导致快速连续点击"延迟+1"按钮时，计数器不会按预期递增。

**原始代码**:
```javascript
const handleDelayedIncrement = () => {
  setTimeout(() => {
    setCount(count + 1);  // 闭包陷阱：count 是旧值
    console.log('当前count值:', count);
  }, 1000);
};
```

**修复方案**:
使用函数式更新方式 `setCount(prevCount => prevCount + 1)`，这样React会自动传入最新的状态值。

**修复后代码**:
```javascript
const handleDelayedIncrement = () => {
  setTimeout(() => {
    setCount(prevCount => prevCount + 1);  // 使用函数式更新获取最新值
    console.log('延迟+1已触发');
  }, 1000);
};
```

---

### 2. useEffect无限请求

**文件位置**: [frontend/src/components/UserList.js](file:///h:/Task1/dogfooding-3-293/dogfooding-3-293/frontend/src/components/UserList.js)

**问题描述**:
`useEffect` 的依赖数组中包含了 `users` 状态，而 `fetchData` 函数内部又调用了 `setUsers` 更新该状态，导致无限循环：请求数据 -> 更新users -> 触发effect -> 再次请求...

**原始代码**:
```javascript
useEffect(() => {
  const fetchData = async () => {
    // ...请求数据
    setUsers(usersRes.data);  // 更新users状态
  };
  fetchData();
}, [users]);  // 依赖users导致无限循环
```

**修复方案**:
将依赖数组改为空数组 `[]`，使effect只在组件挂载时执行一次。

**修复后代码**:
```javascript
useEffect(() => {
  const fetchData = async () => {
    // ...请求数据
    setUsers(usersRes.data);
  };
  fetchData();
}, []);  // 空依赖数组，只在挂载时执行
```

---

### 3. 事件监听器未清理导致内存泄漏

**文件位置**: [frontend/src/components/ScrollListener.js](file:///h:/Task1/dogfooding-3-293/dogfooding-3-293/frontend/src/components/ScrollListener.js)

**问题描述**:
在 `useEffect` 中注册了 `window.addEventListener('scroll', handleScroll)`，但没有在组件卸载时移除监听器。这导致组件多次挂载/卸载后，会累积大量未清理的事件监听器，造成内存泄漏。

**原始代码**:
```javascript
useEffect(() => {
  const handleScroll = () => {
    setScrollY(window.scrollY);
  };
  window.addEventListener('scroll', handleScroll);
  // 缺少清理函数
}, []);
```

**修复方案**:
在 `useEffect` 中返回清理函数，在组件卸载时移除事件监听器。

**修复后代码**:
```javascript
useEffect(() => {
  const handleScroll = () => {
    setScrollY(window.scrollY);
  };
  window.addEventListener('scroll', handleScroll);

  return () => {
    window.removeEventListener('scroll', handleScroll);  // 清理事件监听器
  };
}, []);
```

---

## 二、后端BUG修复

### 1. 除数为零异常

**文件位置**: [backend/src/main/java/com/example/bugdemo/service/UserService.java:25](file:///h:/Task1/dogfooding-3-293/dogfooding-3-293/backend/src/main/java/com/example/bugdemo/service/UserService.java#L25)

**问题描述**:
`calculateAverageAge()` 方法在计算平均年龄时，直接除以 `userList.size()`，如果用户列表为空会导致 `ArithmeticException: / by zero` 异常。

**原始代码**:
```java
public int calculateAverageAge() {
    int totalAge = 0;
    for (User user : userList) {
        totalAge += user.getAge();
    }
    return totalAge / userList.size();  // 除数为零风险
}
```

**修复方案**:
在除法运算前添加空列表检查，如果列表为空则返回0。

**修复后代码**:
```java
public int calculateAverageAge() {
    if (userList.isEmpty()) {  // 空列表检查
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

### 2. 多线程并发安全问题

**文件位置**: [backend/src/main/java/com/example/bugdemo/service/UserService.java:30](file:///h:/Task1/dogfooding-3-293/dogfooding-3-293/backend/src/main/java/com/example/bugdemo/service/UserService.java#L30)

**问题描述**:
`addUsersConcurrently` 方法中多个线程同时向 `ArrayList` 添加元素。`ArrayList` 不是线程安全的，并发修改可能导致数据丢失、数组越界异常或死循环。

**原始代码**:
```java
private final List<User> userList = new ArrayList<>();  // 非线程安全

public void addUsersConcurrently(List<User> users) throws InterruptedException {
    Runnable task = () -> {
        for (User user : users) {
            userList.add(user);  // 并发修改风险
        }
    };
    // 多个线程同时执行...
}
```

**修复方案**:
将 `ArrayList` 替换为 `CopyOnWriteArrayList`，这是线程安全的并发集合，适合读多写少的场景。

**修复后代码**:
```java
private final List<User> userList = new CopyOnWriteArrayList<>();  // 线程安全

public void addUsersConcurrently(List<User> users) throws InterruptedException {
    Runnable task = () -> {
        for (User user : users) {
            userList.add(user);  // 线程安全操作
        }
    };
    // 多个线程同时执行...
}
```

---

### 3. 静态集合内存泄漏

**文件位置**: [backend/src/main/java/com/example/bugdemo/service/UserService.java:47](file:///h:/Task1/dogfooding-3-293/dogfooding-3-293/backend/src/main/java/com/example/bugdemo/service/UserService.java#L47)

**问题描述**:
`processLargeData` 方法向静态集合 `userCache` 中不断添加数据，但从未清理。由于静态变量的生命周期与应用程序相同，这会导致内存持续增长，最终可能引发 `OutOfMemoryError`。

**原始代码**:
```java
private static final List<User> userCache = new ArrayList<>();

public void processLargeData(int count) {
    for (int i = 0; i < count; i++) {
        User user = new User();
        user.setId((long) i);
        user.setUsername("user" + i);
        userCache.add(user);  // 持续累积，永不清理
    }
}
```

**修复方案**:
在处理新数据前清空缓存，确保缓存不会无限增长。

**修复后代码**:
```java
private static final List<User> userCache = new ArrayList<>();

public void processLargeData(int count) {
    userCache.clear();  // 清理旧数据
    for (int i = 0; i < count; i++) {
        User user = new User();
        user.setId((long) i);
        user.setUsername("user" + i);
        userCache.add(user);
    }
}
```

---

## 三、总结

| BUG类型 | 文件 | 问题 | 修复方式 |
|---------|------|------|----------|
| useState闭包陷阱 | Counter.js | setTimeout中访问旧状态 | 使用函数式更新 |
| useEffect无限请求 | UserList.js | 依赖数组包含被更新的状态 | 使用空依赖数组 |
| 事件监听器内存泄漏 | ScrollListener.js | 未清理事件监听器 | 添加清理函数 |
| 除数为零异常 | UserService.java:25 | 未检查空列表 | 添加空列表判断 |
| 多线程并发安全问题 | UserService.java:30 | ArrayList非线程安全 | 使用CopyOnWriteArrayList |
| 静态集合内存泄漏 | UserService.java:47 | 静态缓存无限增长 | 处理前清空缓存 |

---

## 四、预防建议

1. **React Hooks最佳实践**:
   - 使用函数式更新处理依赖旧状态的异步操作
   - 谨慎设置useEffect依赖数组，避免无限循环
   - 始终在useEffect中返回清理函数

2. **Java并发编程**:
   - 使用线程安全的集合类处理并发场景
   - 注意静态变量的生命周期，避免内存泄漏
   - 进行除法运算前检查除数是否为零
