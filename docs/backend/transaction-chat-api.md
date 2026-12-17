# Transaction and Chat API

All REST endpoints below require:

```http
Authorization: Bearer <JWT>
Content-Type: application/json
```

Base URL during local development: `http://localhost:8080`.

## Transactions

### Purchase requests

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/transactions/requests` | Buyer creates a purchase request |
| GET | `/api/transactions/requests/open` | List open requests |
| GET | `/api/transactions/requests/mine` | List the authenticated buyer's requests |
| PATCH | `/api/transactions/requests/{requestId}/cancel` | Buyer cancels an OPEN request |

Create request body:

```json
{
  "commodityId": 1,
  "quantity": 100,
  "unit": "kg",
  "targetPrice": 5000,
  "description": "Kualitas bagus, panen minggu ini"
}
```

Only users with role `BUYER` can create or cancel purchase requests. A request can only be cancelled while its status is `OPEN`. Pending offers are rejected when the request is cancelled.

### Offers

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/transactions/requests/{requestId}/offers` | Farmer submits an offer |
| GET | `/api/transactions/requests/{requestId}/offers` | Request owner views offers |
| PATCH | `/api/transactions/requests/{requestId}/offers/{offerId}/withdraw` | Farmer withdraws their pending offer |
| POST | `/api/transactions/requests/{requestId}/offers/{offerId}/accept` | Buyer accepts an offer and creates an order |

Offer body:

```json
{
  "offeredPrice": 4500,
  "quantity": 100,
  "message": "Siap dikirim besok"
}
```

The offer quantity must equal the requested quantity. The current request status model has no partial-fulfilment state, so partial offers are rejected rather than incorrectly marking the entire request as fulfilled.

### Orders and reviews

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/transactions/orders/listing` | Buyer orders a listing |
| GET | `/api/transactions/orders/mine` | List orders where the user is buyer or seller |
| GET | `/api/transactions/orders/{orderId}` | Get order detail and items |
| PATCH | `/api/transactions/orders/{orderId}/status` | Update order status |
| POST | `/api/transactions/orders/{orderId}/reviews` | Buyer reviews seller after completion |
| GET | `/api/transactions/sellers/{sellerId}/reviews` | List seller reviews |

Listing order body:

```json
{
  "listingId": 10,
  "quantity": 5,
  "shippingAddress": "Lumajang, Jawa Timur",
  "notes": "Hubungi sebelum dikirim"
}
```

Order status body:

```json
{ "status": "CONFIRMED" }
```

Allowed transitions:

- Seller: `PENDING -> CONFIRMED -> PROCESSING -> SHIPPED`
- Buyer: `SHIPPED -> COMPLETED`
- Buyer or seller: cancel while `PENDING` or `CONFIRMED`

A listing cancellation restores its reserved quantity. Completing a request-based order marks its purchase request `FULFILLED`. A buyer can submit one review for each completed order; rating range is 1–5.

Payment status currently remains `UNPAID`; no payment gateway is connected.

## Chat REST API

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/chat/conversations/direct` | Create or retrieve a direct conversation |
| POST | `/api/chat/conversations/group` | Create a group conversation |
| GET | `/api/chat/conversations` | List the user's conversations |
| GET | `/api/chat/conversations/{conversationId}/messages` | Read conversation messages |
| POST | `/api/chat/conversations/{conversationId}/messages` | Send a text message |
| PATCH | `/api/chat/messages/{messageId}` | Edit own message |
| DELETE | `/api/chat/messages/{messageId}` | Soft-delete own message |
| POST | `/api/chat/messages/{messageId}/attachments` | Store attachment metadata and URL |
| GET | `/api/chat/messages/{messageId}/attachments` | List message attachments |
| POST | `/api/chat/conversations/{conversationId}/calls` | Create an AUDIO or VIDEO call session |
| PATCH | `/api/chat/calls/{callId}/status` | Update call session status |
| GET | `/api/chat/conversations/{conversationId}/calls` | Get call history |
| POST | `/api/chat/admin/messages/{messageId}/moderation` | Admin hides, restores, or deletes a message |

Direct conversation body:

```json
{ "recipientId": 2 }
```

Group conversation body (2–20 additional members):

```json
{ "participantIds": [2, 3, 4] }
```

Send message body:

```json
{ "content": "Halo, apakah stok masih tersedia?" }
```

Attachment metadata body:

```json
{
  "fileUrl": "https://storage.example.com/file.jpg",
  "fileName": "produk.jpg",
  "fileType": "image/jpeg",
  "fileSize": 102400
}
```

The attachment endpoint stores metadata and a URL; it does not upload bytes to object storage. Maximum declared file size is 25 MB.

Call creation body:

```json
{ "callType": "VIDEO" }
```

Call status body:

```json
{ "status": "ONGOING" }
```

Call status flow: `RINGING -> ONGOING -> COMPLETED`, or `RINGING -> REJECTED/CANCELLED`.

### WebRTC signaling

After creating a call session, both peers connect to `/ws` using the STOMP JWT authentication described below and subscribe to:

```
/user/queue/call-signals
```

Send signaling messages to `/app/chat/calls/{callId}/signal`. The server validates that both sender and target are members of the call conversation, then forwards the signal to the target user's queue. Supported message types:

Offer:

```json
{
  "targetUserId": 2,
  "type": "OFFER",
  "sdp": "v=0..."
}
```

Answer:

```json
{
  "targetUserId": 1,
  "type": "ANSWER",
  "sdp": "v=0..."
}
```

ICE candidate:

```json
{
  "targetUserId": 1,
  "type": "ICE_CANDIDATE",
  "candidate": "candidate:...",
  "sdpMid": "0",
  "sdpMLineIndex": 0
}
```

Signaling payloads are forwarded in memory and are not stored in PostgreSQL. The frontend must still implement `RTCPeerConnection`, camera/microphone permissions, and media tracks; media itself is peer-to-peer.

## Live chat events (STOMP over WebSocket)

WebSocket endpoint:

```
ws://localhost:8080/ws
```

Connect with a STOMP `CONNECT` frame containing the JWT:

```text
CONNECT
accept-version:1.2
Authorization:Bearer <JWT>

^@
```

Subscribe to a conversation topic:

```
SUBSCRIBE
id:conversation-10
destination:/topic/conversations/10

^@
```

The server checks the authenticated user's membership before allowing a conversation subscription. Clients cannot send messages through STOMP `SEND`; message writes must use the authenticated REST endpoints. The server publishes events after the database transaction commits.

Events are sent to `/topic/conversations/{conversationId}`:

| Event | Payload fields |
|---|---|
| `MESSAGE_CREATED` | `message` |
| `MESSAGE_UPDATED` | `message` |
| `MESSAGE_DELETED` | `messageId`, `conversationId` |
| `MESSAGE_MODERATED` | `messageId`, `action` |
| `ATTACHMENT_ADDED` | `attachment` |
| `CALL_CREATED` | `call` |
| `CALL_STATUS_UPDATED` | `call` |

Example event:

```json
{
  "event": "MESSAGE_CREATED",
  "message": {
    "id": 101,
    "conversationId": 10,
    "senderId": 1,
    "content": "Halo!",
    "messageType": "TEXT",
    "createdAt": "2026-12-17T12:00:00"
  }
}
```

Use the REST history endpoint when opening a conversation or reconnecting; WebSocket events are for live updates and are not a durable message history.

## Remaining integrations

- Configure allowed WebSocket origins for the deployed frontend instead of the current permissive development setting.
- Connect an actual file-storage provider for attachment uploads.
- Implement client-side `RTCPeerConnection`, camera/microphone permissions, and media handling for audio/video calls.
- Integrate a payment provider before changing order payment status.
