export interface ApiFootballVenue {
  id: number | null
  name: string | null
  city: string | null
}

export interface ApiFootballFixtureStatus {
  long: string
  short: string
  elapsed: number | null
  extra: number | null
}

export interface ApiFootballFixture {
  id: number
  referee: string | null
  date: string
  venue: ApiFootballVenue | null
  status: ApiFootballFixtureStatus
}

export interface ApiFootballLeague {
  id: number
  name: string
  country: string
  logo: string
  season: number
  round: string
}

export interface ApiFootballTeam {
  id: number
  name: string
  logo: string
  winner: boolean | null
}

export interface ApiFootballTeams {
  home: ApiFootballTeam
  away: ApiFootballTeam
}

export interface ApiFootballGoals {
  home: number | null
  away: number | null
}

export interface ApiFootballScore {
  halftime: ApiFootballGoals
  fulltime: ApiFootballGoals
}

export interface ApiFootballEvent {
  time: {
    elapsed: number
    extra: number | null
  }
  team: {
    id: number
    name: string
    logo: string
  }
  player: {
    id: number | null
    name: string | null
  }
  assist: {
    id: number | null
    name: string | null
  }
  type: string
  detail: string
}

export interface ApiFootballLineupPlayer {
  player: {
    id: number
    name: string
    number: number
    pos: string
    grid: string | null
  }
}

export interface ApiFootballLineup {
  team: {
    id: number
    name: string
    logo: string
  }
  formation: string | null
  coach: {
    id: number | null
    name: string | null
    photo: string | null
  } | null
  startXI: ApiFootballLineupPlayer[]
  substitutes: ApiFootballLineupPlayer[]
}

export interface ApiFootballStatisticItem {
  type: string
  value: string | number | null
}

export interface ApiFootballTeamStatistics {
  team: {
    id: number
    name: string
    logo: string
  }
  statistics: ApiFootballStatisticItem[]
}

export interface ApiFootballMatch {
  fixture: ApiFootballFixture
  league: ApiFootballLeague
  teams: ApiFootballTeams
  goals: ApiFootballGoals
  score: ApiFootballScore
  events?: ApiFootballEvent[]
  lineups?: ApiFootballLineup[]
  statistics?: ApiFootballTeamStatistics[]
}


// --- PREDICTIONS ---
export interface ApiFootballPredictionWinner {
  id: number
  name: string
  comment: string | null
}

export interface ApiFootballPredictionPercent {
  home: string
  draw: string
  away: string
}

export interface ApiFootballPrediction {
  winner: ApiFootballPredictionWinner | null
  advice: string | null
  percent: ApiFootballPredictionPercent
}

export interface ApiFootballComparison {
  form: { home: string; away: string }
  att: { home: string; away: string }
  def: { home: string; away: string }
  poisson_distribution: { home: string; away: string }
  h2h: { home: string; away: string }
  total: { home: string; away: string }
}

export interface ApiFootballPredictionResponse {
  predictions: ApiFootballPrediction
  comparison: ApiFootballComparison
}

// --- STANDINGS STORICI (formato API-Football) ---
export interface ApiFootballStandingTeam {
  id: number
  name: string
  logo: string
}

export interface ApiFootballStandingRow {
  rank: number
  team: ApiFootballStandingTeam
  points: number
  goalsDiff: number
  form: string | null
  all: {
    played: number
    win: number
    draw: number
    lose: number
    goals: { for: number; against: number }
  }
}

// --- STATISTICHE STAGIONALI SQUADRA (response è un OGGETTO, non array!) ---
export interface ApiFootballTeamSeasonStats {
  form: string | null
  fixtures: {
    played: { home: number; away: number; total: number }
    wins: { home: number; away: number; total: number }
    draws: { home: number; away: number; total: number }
    loses: { home: number; away: number; total: number }
  }
  goals: {
    for: {
      total: { home: number; away: number; total: number }
      average: { home: string; away: string; total: string }
      minute: Record<string, { total: number | null; percentage: string | null }>
    }
    against: {
      total: { home: number; away: number; total: number }
      minute: Record<string, { total: number | null; percentage: string | null }>
    }
  }
  lineups: Array<{ formation: string; played: number }>
  clean_sheet: { home: number; away: number; total: number }
  failed_to_score: { home: number; away: number; total: number }
}

// --- PLAYERS ---
export interface ApiFootballPlayer {
  id: number
  name: string
  age: number | null
  nationality: string | null
  photo: string | null
}

export interface ApiFootballPlayerStats {
  games: {
    appearences: number | null  // NB: "appearences" con 2 e (typo dell'API)
    minutes: number | null
    position: string | null
    rating: string | null
  }
  shots: { total: number | null; on: number | null }
  goals: { total: number | null; assists: number | null }
  passes: { total: number | null; key: number | null; accuracy: number | null }
  tackles: { total: number | null; interceptions: number | null }
  cards: { yellow: number | null; red: number | null }
}

export interface ApiFootballPlayerResponse {
  player: ApiFootballPlayer
  statistics: ApiFootballPlayerStats[]
}
