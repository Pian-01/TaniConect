export interface ChatMessage {
  id: number;
  conversation_id: number;
  sender_id: number;
  sender_name: string;
  content: string;
  sent_at: string;
  is_read: boolean;
}

export interface Conversation {
  id: number;
  partner_id: number;
  partner_name: string;
  partner_role: 'FARMER' | 'BUYER';
  partner_district: string;
  listing_id?: number;
  listing_title?: string;
  listing_price?: number;
  listing_unit?: string;
  last_message: string;
  last_time: string;
  unread_count: number;
  messages: ChatMessage[];
}