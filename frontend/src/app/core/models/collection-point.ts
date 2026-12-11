export interface CollectionPoint {
  id: number;
  companyId: number;
  name: string;
  address: string;
  latitude: number;
  longitude: number;
  openingHours: string;
  active: boolean;
}

/** Respuesta de /nearby: no trae "active", pero sí la distancia. */
export interface NearbyPoint {
  id: number;
  companyId: number;
  name: string;
  address: string;
  latitude: number;
  longitude: number;
  openingHours: string;
  distanceKm: number;
}

export interface CollectionPointRequest {
  name: string;
  address: string;
  latitude: number;
  longitude: number;
  openingHours: string;
}