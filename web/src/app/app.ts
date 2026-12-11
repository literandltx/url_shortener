import { KeyValuePipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface ShortLink {
  shortCode?: string;
  shortUrl: string;
  originalUrl: string;
}

@Component({
  selector: 'app-root',
  imports: [FormsModule, KeyValuePipe],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  private http = inject(HttpClient);

  readonly size = 20;
  url = '';
  customCode = '';
  sort = 'createdAt';

  links = signal<ShortLink[]>([]);
  page = signal(0);
  stats = signal<{ url: string; data: Record<string, unknown> } | null>(null);
  error = signal('');

  constructor() {
    this.load();
  }

  create() {
    const body = { url: this.url.trim(), customCode: this.customCode.trim() || null };
    this.error.set('');
    this.http.post<ShortLink>('/api/links', body).subscribe({
      next: () => {
        this.url = '';
        this.customCode = '';
        this.goTo(0);
      },
      error: err => this.fail(err),
    });
  }

  load() {
    const params = { page: this.page(), size: this.size, sort: `${this.sort},desc` };
    this.http.get<ShortLink[]>('/api/links', { params }).subscribe({
      next: links => this.links.set(links),
      error: err => this.fail(err),
    });
  }

  changeSort(sort: string) {
    this.sort = sort;
    this.goTo(0);
  }

  goTo(page: number) {
    this.page.set(page);
    this.stats.set(null);
    this.load();
  }

  toggleStats(link: ShortLink) {
    if (this.stats()?.url === link.shortUrl) {
      this.stats.set(null);
      return;
    }
    const code = link.shortCode ?? link.shortUrl.split('/').pop()!;
    this.error.set('');
    this.http.get<Record<string, unknown>>(`/api/links/${encodeURIComponent(code)}/stats`).subscribe({
      next: data => this.stats.set({ url: link.shortUrl, data }),
      error: err => this.fail(err),
    });
  }

  private fail(err: HttpErrorResponse) {
    this.error.set(err.error?.message ?? 'Request failed. Check that the API is running.');
  }
}
