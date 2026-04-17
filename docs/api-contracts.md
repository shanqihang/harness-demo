# API 合约文档（API Contracts）

本文档记录所有 HTTP 端点的契约。
AI Agent 在新增或修改端点时必须同步更新此文档。

---

## Base URL

```
http://localhost:8080/api/v1
```

---

## 端点列表

### POST /orders — 创建订单

**请求体**
```json
{
  "customerId": "customer-001"
}
```

**响应 201 Created**
```json
{
  "id": 1,
  "customerId": "customer-001",
  "status": "PENDING",
  "items": [],
  "totalAmount": 0,
  "createdAt": "2026-04-17T10:00:00",
  "updatedAt": null
}
```

**错误场景**
- `400 Bad Request`：customerId 为空

---

### GET /orders/{id} — 查询订单详情

**路径参数**: `id` 订单ID

**响应 200 OK**
```json
{
  "id": 1,
  "customerId": "customer-001",
  "status": "CONFIRMED",
  "items": [
    {
      "id": 1,
      "productId": "product-A",
      "quantity": 2,
      "price": 99.90,
      "subtotal": 199.80
    }
  ],
  "totalAmount": 199.80,
  "createdAt": "2026-04-17T10:00:00",
  "updatedAt": "2026-04-17T10:05:00"
}
```

**错误场景**
- `400 Bad Request`：订单不存在

---

### GET /orders?customerId={id} — 查询客户订单列表

**查询参数**: `customerId` 客户ID

**响应 200 OK**: 订单数组

---

### POST /orders/{id}/items — 添加商品

**请求体**
```json
{
  "productId": "product-A",
  "quantity": 2,
  "price": 99.90
}
```

**错误场景**
- `400 Bad Request`：参数不合法
- `422 Unprocessable Entity`：订单状态不是 PENDING

---

### POST /orders/{id}/confirm — 确认订单

**响应**: 更新后的订单

**错误场景**
- `422 Unprocessable Entity`：订单为空或状态不是 PENDING

---

### POST /orders/{id}/cancel — 取消订单

**响应**: 更新后的订单

**错误场景**
- `422 Unprocessable Entity`：订单已发货或已完成

---

## 错误响应格式（RFC 9457 Problem Detail）

```json
{
  "type": "about:blank",
  "title": "订单操作失败",
  "status": 400,
  "detail": "订单不存在: 999",
  "instance": "/api/v1/orders/999"
}
```

参数校验错误时附加 `fieldErrors` 字段：
```json
{
  "title": "参数校验失败",
  "status": 400,
  "detail": "请求参数不合法",
  "fieldErrors": {
    "customerId": "不能为空",
    "quantity": "数量必须大于0"
  }
}
```
