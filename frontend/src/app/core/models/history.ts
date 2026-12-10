export type MovementType =
  'COLLECTION_REQUEST' | 'DELIVERY' | 'REDEMPTION';

export interface HistoryMovement {
  type: MovementType;
  referenceId: number;
  date: string | null;
  description: string;
  points: number;
}

export interface History {
  userId: number;
  earnedPoints: number;
  spentPoints: number;
  balance: number;
  movements: HistoryMovement[];
}