export interface PostComment {
  id: number;
  post_id: number;
  user_id: number;
  user_name: string;
  user_role: 'FARMER' | 'BUYER';
  content: string;
  created_at: string;
}

export interface CommunityPost {
  id: number;
  user_id: number;
  author_name: string;
  author_role: 'FARMER' | 'BUYER';
  district_name: string;
  topic: 'Budidaya' | 'Hama & Penyakit' | 'Pemasaran' | 'Teknologi Tani';
  title: string;
  content: string;
  image_url?: string;
  likes_count: number;
  is_liked: boolean;
  comments: PostComment[];
  created_at: string;
}