import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CommunityService } from '../../core/services/community';
import { AuthService } from '../../services/auth';
import { CommunityPost } from '../../models/community.model';

@Component({
  selector: 'app-komunitas',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './komunitas.html',
  styleUrl: './komunitas.css'
})
export class Komunitas {
  communityService = inject(CommunityService);
  authService = inject(AuthService);

  showPostModal = signal(false);
  expandedComments = signal<Record<number, boolean>>({ 1: true });
  commentInputs: Record<number, string> = {};

  // Form buat diskusi baru
  newTopic: CommunityPost['topic'] = 'Budidaya';
  newTitle = '';
  newContent = '';

  posts = this.communityService.filteredPosts;
  topics = this.communityService.topics;

  topContributors = [
    { rank: '01', name: 'Budi Santoso', role: 'Petani cabai', avatarUrl: '' },
    { rank: '02', name: 'Sari Wulandari', role: 'Petani hortikultura', avatarUrl: '' },
    { rank: '03', name: 'Ahmad Fauzi', role: 'Petani jagung', avatarUrl: '' }
  ];

  toggleComments(postId: number) {
    this.expandedComments.update(state => ({
      ...state,
      [postId]: !state[postId]
    }));
  }

  submitPost() {
    if (!this.newTitle.trim() || !this.newContent.trim()) {
      alert('Mohon isi judul dan isi diskusi terlebih dahulu.');
      return;
    }

    const user = this.authService.currentUser();
    const role = this.authService.activeRole() === 'BUYER' ? 'BUYER' : 'FARMER';

    this.communityService.addPost({
      user_id: user?.id || 1,
      author_name: user?.name || 'Alfian Ishaq',
      author_role: role,
      district_name: (user as any)?.district_name || 'Kec. Pujon, Malang',
      topic: this.newTopic,
      title: this.newTitle.trim(),
      content: this.newContent.trim()
    });

    this.newTitle = '';
    this.newContent = '';
    this.showPostModal.set(false);
  }

  submitComment(postId: number) {
    const text = this.commentInputs[postId];
    if (!text || !text.trim()) return;

    const user = this.authService.currentUser();
    const role = this.authService.activeRole() === 'BUYER' ? 'BUYER' : 'FARMER';

    this.communityService.addComment(
      postId,
      user?.id || 1,
      user?.name || 'Alfian Ishaq',
      role,
      text
    );

    this.commentInputs[postId] = '';
    this.expandedComments.update(state => ({ ...state, [postId]: true }));
  }

  getInitials(name: string): string {
    return name
      .split(' ')
      .map(n => n[0])
      .slice(0, 2)
      .join('')
      .toUpperCase();
  }
}