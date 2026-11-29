import type { SquadraBase } from "./SquadraBase"

export interface RigaClassifica {
  position: number
  team: SquadraBase
  playedGames: number
  form: string | null
  won: number
  draw: number
  lost: number
  points: number
  goalsFor: number
  goalsAgainst: number
  goalDifference: number
}