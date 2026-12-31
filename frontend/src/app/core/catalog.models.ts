export interface ProductCard {
  id: string;
  slug: string;
  name: string;
  code: string;
  wholesalePrice: number;
  imageUrl: string | null;
  available: boolean;
}

export interface CatalogResponse {
  items: ProductCard[];
}

export interface ProductVariant {
  id: string;
  sku: string;
  color: string;
  size: string;
  stock: number;
  available: boolean;
}

export interface ProductDetail {
  id: string;
  slug: string;
  name: string;
  code: string;
  description: string;
  wholesalePrice: number;
  images: string[];
  variants: ProductVariant[];
}

export interface CategoryOption {
  id: string;
  name: string;
  slug: string;
}

export interface CatalogFilterOptions {
  categories: CategoryOption[];
  sizes: string[];
  colors: string[];
}

export interface CatalogFilters {
  q: string;
  categoria: string;
  tamanho: string;
  cor: string;
  precoMin: string;
  precoMax: string;
}
