import { Injectable, signal, computed } from '@angular/core';
import { Conversation } from '../../models/chat.model';
import { Listing } from '../../models/marketplace.model';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private _conversations = signal<Conversation[]>([
    {
      id: 1,
      partner_id: 4,
      partner_name: 'Rendra Wijaya',
      partner_role: 'BUYER',
      partner_district: 'Kec. Lowokwaru, Malang',
      listing_id: 101,
      listing_title: 'Cabai Merah Keriting Segar Baru Petik',
      listing_price: 38000,
      listing_unit: 'kg',
      last_message: 'Siap Pak, besok pagi saya ambil 25 kg di Pujon ya.',
      last_time: '10:32',
      unread_count: 1,
      messages: [
        {
          id: 1001,
          conversation_id: 1,
          sender_id: 4,
          sender_name: 'Rendra Wijaya',
          content: 'Halo Pak Alfian, stok cabai merah keriting untuk besok pagi masih aman 25 kg?',
          sent_at: '10:25',
          is_read: true
        },
        {
          id: 1002,
          conversation_id: 1,
          sender_id: 1,
          sender_name: 'Alfian Ishaq',
          content: 'Halo Mas Rendra, aman sekali. Besok jam 6 pagi baru selesai petik.',
          sent_at: '10:28',
          is_read: true
        },
        {
          id: 1003,
          conversation_id: 1,
          sender_id: 4,
          sender_name: 'Rendra Wijaya',
          content: 'Siap Pak, besok pagi saya ambil 25 kg di Pujon ya.',
          sent_at: '10:32',
          is_read: false
        }
      ]
    },
    {
      id: 2,
      partner_id: 2,
      partner_name: 'Siti Aminah',
      partner_role: 'FARMER',
      partner_district: 'Kec. Kepanjen, Malang',
      listing_id: 102,
      listing_title: 'Beras Organik Pandan Wangi Pulen (5kg / Karung)',
      listing_price: 14500,
      listing_unit: 'kg',
      last_message: 'Terima kasih banyak infonya Bu Siti.',
      last_time: 'Kemarin',
      unread_count: 0,
      messages: [
        {
          id: 2001,
          conversation_id: 2,
          sender_id: 1,
          sender_name: 'Alfian Ishaq',
          content: 'Permisi Bu Siti, untuk pengiriman beras ke area Malang Kota minimal berapa karung?',
          sent_at: 'Kemarin',
          is_read: true
        },
        {
          id: 2002,
          conversation_id: 2,
          sender_id: 2,
          sender_name: 'Siti Aminah',
          content: 'Minimal 4 karung (20 kg) sudah gratis ongkir untuk wilayah Malang Kota, Mas.',
          sent_at: 'Kemarin',
          is_read: true
        },
        {
          id: 2003,
          conversation_id: 2,
          sender_id: 1,
          sender_name: 'Alfian Ishaq',
          content: 'Terima kasih banyak infonya Bu Siti.',
          sent_at: 'Kemarin',
          is_read: true
        }
      ]
    }
  ]);

  selectedConversationId = signal<number>(1);
  searchQuery = signal<string>('');

  readonly conversations = this._conversations.asReadonly();

  readonly filteredConversations = computed(() => {
    const q = this.searchQuery().toLowerCase().trim();
    if (!q) return this._conversations();
    return this._conversations().filter(
      c =>
        c.partner_name.toLowerCase().includes(q) ||
        (c.listing_title && c.listing_title.toLowerCase().includes(q))
    );
  });

  readonly activeConversation = computed(() => {
    const id = this.selectedConversationId();
    return this._conversations().find(c => c.id === id) || this._conversations()[0] || null;
  });

  selectConversation(id: number) {
    this.selectedConversationId.set(id);
    this._conversations.update(list =>
      list.map(conv =>
        conv.id === id
          ? {
              ...conv,
              unread_count: 0,
              messages: conv.messages.map(m => ({ ...m, is_read: true }))
            }
          : conv
      )
    );
  }

  sendMessage(conversationId: number, senderId: number, senderName: string, content: string) {
    if (!content.trim()) return;
    const now = new Date();
    const timeStr = now.toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' });

    this._conversations.update(list =>
      list.map(conv => {
        if (conv.id !== conversationId) return conv;
        const nextMsgId = Math.max(1000, ...conv.messages.map(m => m.id)) + 1;
        return {
          ...conv,
          last_message: content.trim(),
          last_time: timeStr,
          messages: [
            ...conv.messages,
            {
              id: nextMsgId,
              conversation_id: conversationId,
              sender_id: senderId,
              sender_name: senderName,
              content: content.trim(),
              sent_at: timeStr,
              is_read: true
            }
          ]
        };
      })
    );
  }

  // Dipanggil saat user klik tombol "Chat" pada kartu produk Marketplace
  startChatFromListing(item: Listing) {
    const existing = this._conversations().find(c => c.partner_id === item.farmer_id);
    if (existing) {
      this._conversations.update(list =>
        list.map(c =>
          c.id === existing.id
            ? {
                ...c,
                listing_id: item.id,
                listing_title: item.title,
                listing_price: item.price,
                listing_unit: item.unit
              }
            : c
        )
      );
      this.selectConversation(existing.id);
      return;
    }

    const nextId = Math.max(0, ...this._conversations().map(c => c.id)) + 1;
    const created: Conversation = {
      id: nextId,
      partner_id: item.farmer_id,
      partner_name: item.farmer_name,
      partner_role: 'FARMER',
      partner_district: item.district_name,
      listing_id: item.id,
      listing_title: item.title,
      listing_price: item.price,
      listing_unit: item.unit,
      last_message: `Menanyakan produk: ${item.title}`,
      last_time: 'Baru saja',
      unread_count: 0,
      messages: []
    };
    this._conversations.update(list => [created, ...list]);
    this.selectedConversationId.set(nextId);
  }
}