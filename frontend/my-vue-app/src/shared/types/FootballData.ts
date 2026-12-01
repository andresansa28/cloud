export interface FootballDataPlayer {
  id: number
  name: string
  nationality: string | null
  section?: string
}

export interface FootballDataTeam {
  id: number
  name: string
  shortName: string
  tla: string
  crest: string
}

export interface FootballDataCompetition {
  id: number
  name: string
  code?: string | null
  emblem?: string | null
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

export interface FootballDataTeamMatch {
  id: number
  utcDate: string
  status: string
  matchday: number | null
  competition: FootballDataCompetition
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

export interface FootballDataTeamMatchesResponse {
  matches: FootballDataTeamMatch[]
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
  count: number
  scorers: FootballDataScorer[]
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

export interface FootballDataStanding {
  type: 'TOTAL' | 'HOME' | 'AWAY' | string
  table: import('./RigaClassifica').RigaClassifica[]
}

export interface FootballDataStandingsResponse {
  competition: import('./Competizione').Competizione
  season: {
    currentMatchday: number
    startDate: string
    endDate: string
  } | null
  standings: FootballDataStanding[]
}

export interface FootballDataMatchesResponse {
  matches: FootballDataMatch[]
}
