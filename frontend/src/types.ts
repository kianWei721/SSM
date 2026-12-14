export interface User { id: number; login: string; name: string | null; role: string; phone: string | null }
export interface Agent { id: number; name: string | null }
export interface Listing {
  id: number; title: string; type: string; status: string;
  salePrice: number | null; rentPrice: number | null; areaSize: number | null;
  area: string | null; description: string | null; pictures: string | null;
  publisherId: number | null; agentId: number | null
}
export interface ListingInput {
  title: string; type: string; salePrice: number | null; rentPrice: number | null;
  areaSize: number | null; area: string; description: string; agentId: number | null
}
export interface Appointment {
  id: number; listingId: number; status: string; message: string | null; reply: string | null;
  createdAt: string | number | null; phone: string | null; listingTitle: string | null
}
export interface Page<T> { items: T[]; total: number; page: number; size: number }

export interface Comment { id: number; authorId: number; author: string | null; content: string; createdAt: string | number | null }
export interface Article { id: number; title: string; content: string; createdAt: string | number | null }
export interface Template { id: number; title: string }
