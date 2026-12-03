import { Injectable, signal, computed } from '@angular/core';
import { CommunityPost } from '../../models/community.model';

@Injectable({
  providedIn: 'root'
})
export class CommunityService {
  readonly topics: Array<CommunityPost['topic']> = [
    'Budidaya',
    'Hama & Penyakit',
    'Pemasaran',
    'Teknologi Tani'
  ];

  private _posts = signal<CommunityPost[]>([
    {
      id: 1,
      user_id: 1,
      author_name: 'Alfian Ishaq',
      author_role: 'FARMER',
      district_name: 'Kec. Pujon, Malang',
      topic: 'Hama & Penyakit',
      title: 'Tips mengatasi keriting daun pada tanaman cabai saat musim hujan',
      content:
        'Belakangan curah hujan di Pujon cukup tinggi dan mulai muncul serangan kutu kebul. Sejauh ini saya rutin menyemprot pestisida nabati ekstrak daun mimba setiap 4 hari sekali dan memangkas daun bawah agar sirkulasi udara lancar. Ada rekan petani lain yang punya racikan efektif?',
      likes_count: 18,
      is_liked: false,
      created_at: '2 jam yang lalu',
      comments: [
        {
          id: 101,
          post_id: 1,
          user_id: 3,
          user_name: 'Budi Santoso',
          user_role: 'FARMER',
          content: 'Setuju Mas Alfian, tambahan perangkap likat kuning (yellow trap) di pinggir bedengan juga sangat membantu mengurangi populasi kutu kebul.',
          created_at: '1 jam yang lalu'
        }
      ]
    },
    {
      id: 2,
      user_id: 2,
      author_name: 'Siti Aminah',
      author_role: 'FARMER',
      district_name: 'Kec. Kepanjen, Malang',
      topic: 'Pemasaran',
      title: 'Peluang kemitraan pasokan beras organik ke katering & restoran Malang',
      content:
        'Bulan depan kelompok tani kami panen sekitar 2 ton beras Pandan Wangi organik. Bagi pembeli atau mitra restoran di area Malang Raya yang butuh pasokan rutin mingguan dengan harga langsung petani, silakan diskusi di sini.',
      likes_count: 24,
      is_liked: true,
      created_at: '5 jam yang lalu',
      comments: []
    },
    {
      id: 3,
      user_id: 4,
      author_name: 'Rendra Wijaya',
      author_role: 'BUYER',
      district_name: 'Kec. Lowokwaru, Malang',
      topic: 'Teknologi Tani',
      title: 'Penggunaan sistem irigasi tetes sederhana untuk greenhouse tomat',
      content:
        'Kemarin sempat berkunjung ke kebun mitra di Dau yang pakai sistem drip irrigation pakai botol dan selang PE 7mm. Hemat air sampai 40% dan pertumbuhan buah jauh lebih seragam.',
      likes_count: 15,
      is_liked: false,
      created_at: '1 hari yang lalu',
      comments: []
    }
  ]);

  selectedTopic = signal<string>('SEMUA');
  searchQuery = signal<string>('');

  readonly posts = this._posts.asReadonly();

  readonly filteredPosts = computed(() => {
    const topic = this.selectedTopic();
    const q = this.searchQuery().toLowerCase().trim();

    return this._posts().filter(post => {
      const matchTopic = topic === 'SEMUA' || post.topic === topic;
      const matchSearch =
        !q ||
        post.title.toLowerCase().includes(q) ||
        post.content.toLowerCase().includes(q) ||
        post.author_name.toLowerCase().includes(q);
      return matchTopic && matchSearch;
    });
  });

  addPost(newPost: Omit<CommunityPost, 'id' | 'likes_count' | 'is_liked' | 'comments' | 'created_at'>) {
    const nextId = Math.max(0, ...this._posts().map(p => p.id)) + 1;
    const created: CommunityPost = {
      ...newPost,
      id: nextId,
      likes_count: 0,
      is_liked: false,
      comments: [],
      created_at: 'Baru saja'
    };
    this._posts.update(list => [created, ...list]);
  }

  toggleLike(postId: number) {
    this._posts.update(list =>
      list.map(post => {
        if (post.id !== postId) return post;
        const nextLiked = !post.is_liked;
        return {
          ...post,
          is_liked: nextLiked,
          likes_count: nextLiked ? post.likes_count + 1 : post.likes_count - 1
        };
      })
    );
  }

  addComment(postId: number, userId: number, userName: string, userRole: 'FARMER' | 'BUYER', content: string) {
    if (!content.trim()) return;
    this._posts.update(list =>
      list.map(post => {
        if (post.id !== postId) return post;
        const nextCommentId = Math.max(100, ...post.comments.map(c => c.id)) + 1;
        return {
          ...post,
          comments: [
            ...post.comments,
            {
              id: nextCommentId,
              post_id: postId,
              user_id: userId,
              user_name: userName,
              user_role: userRole,
              content: content.trim(),
              created_at: 'Baru saja'
            }
          ]
        };
      })
    );
  }
}