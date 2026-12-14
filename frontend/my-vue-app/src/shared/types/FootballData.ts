export interface FootballDataArea {
  id: number
  name: string
  code: string
  flag: string
}

export interface FootballDataCompetition {
  id: number
  name: string
  code?: string | null
  type?: string
  emblem?: string | null
  area?: FootballDataArea
}

export interface FootballDataTeam {
  id: number
  name: string
  shortName: string
  tla: string
  crest: string
}

export interface FootballDataTeamDetails extends FootballDataTeam {
  founded?: number | null
  clubColors?: string | null
  venue?: string | null
  runningCompetitions?: FootballDataCompetition[]
  coach?: {
    id?: number | null
    name?: string | null
    nationality?: string | null
  } | null
  squad?: Array<{
    id: number
    name: string
    position?: string | null
    dateOfBirth?: string | null
    nationality?: string | null
  }>
}

export interface RigaClassifica {
  position: number
  team: FootballDataTeam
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

export interface FootballDataStanding {
  type: 'TOTAL' | 'HOME' | 'AWAY' | string
  table: RigaClassifica[]
}

export interface FootballDataStandingsResponse {
  competition: FootballDataCompetition
  season: {
    currentMatchday: number
    startDate: string
    endDate: string
  } | null
  standings: FootballDataStanding[]
}

export interface FootballDataMatch {
  id: number
  matchday: number | null
  status: string
  homeTeam: Pick<FootballDataTeam, 'id' | 'shortName' | 'crest'>
  awayTeam: Pick<FootballDataTeam, 'id' | 'shortName' | 'crest'>
  score: {
    winner: 'HOME_TEAM' | 'DRAW' | 'AWAY_TEAM' | null
    fullTime: {
      home: number | null
      away: number | null
    }
  }
}

export interface FootballDataMatchesResponse {
  matches: FootballDataMatch[]
}

export interface FootballDataTeamMatch extends FootballDataMatch {
  utcDate: string
  competition: FootballDataCompetition
}

export interface FootballDataTeamMatchesResponse {
  matches: FootballDataTeamMatch[]
}

export interface FootballDataPlayer {
  id: number
  name: string
  nationality: string | null
}

export interface FootballDataScorer {
  player: FootballDataPlayer
  team: FootballDataTeam
  playedMatches: number
  goals: number
  assists?: number | null
  penalties?: number | null
}

export interface FootballDataScorersResponse {
  scorers: FootballDataScorer[]
}
