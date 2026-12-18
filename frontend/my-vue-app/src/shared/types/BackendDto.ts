// DTO restituiti dal backend Java Spring Boot + MySQL.
// Predisposto per i futuri DTO del backend:
// - ReportAiDto

export interface UtenteResponseDto {
  id: number
  username: string
}

export interface SquadraPreferitaDto {
  footballDataTeamId: number
  nome: string
  stemma: string | null
  competitionCode: string | null
}

export interface CompetizionePreferitaDto {
  competitionId: number
  code: string | null
  name: string
  emblem: string | null
}

export interface PreferitiUtenteDto {
  squadre: SquadraPreferitaDto[]
  competizioni: CompetizionePreferitaDto[]
}

export interface RigaClassificaDto {
  posizione: number
  squadraId: number
  squadraNome: string
  squadraLogo: string
  partiteGiocate: number
  vittorie: number
  pareggi: number
  sconfitte: number
  golFatti: number
  golSubiti: number
  differenzaReti: number
  punti: number
  forma?: string | null
}

export interface ModuloSquadraDto {
  modulo: string
  partiteGiocate: number
}

export interface StatisticaSquadraDto {
  forma: string | null
  giocateCasa: number
  giocateTrasferta: number
  giocateTotali: number
  vittorieCasa: number
  vittorieTrasferta: number
  vittorieTotali: number
  pareggiCasa: number
  pareggiTrasferta: number
  pareggiTotali: number
  sconfitteCasa: number
  sconfitteTrasferta: number
  sconfitteTotali: number
  cleanSheetTotali: number
  senzaSegnareTotali: number
  golFattiCasa: number
  golFattiTrasferta: number
  golFattiTotali: number
  golSubitiCasa: number
  golSubitiTrasferta: number
  golSubitiTotali: number
  golFattiPerFascia: number[]   // 6 valori: ['0-15', '16-30', '31-45', '46-60', '61-75', '76-90']
  golSubitiPerFascia: number[]  // 6 valori: ['0-15', '16-30', '31-45', '46-60', '61-75', '76-90']
  moduli: ModuloSquadraDto[]
}

export interface PrestazioneCalciatoreDto {
  calciatoreId: number
  nome: string
  eta: number | null
  nazionalita: string | null
  photo: string | null
  posizione: string | null
  presenze: number | null
  minuti: number | null
  voto: number | null
  tiriTotali: number | null
  tiriInPorta: number | null
  gol: number | null
  assist: number | null
  passaggiChiave: number | null
  contrasti: number | null
  gialli: number | null
  rossi: number | null
}

export interface AreaDto {
  id: number
  name: string | null
  code: string | null
  flag: string | null
}

export interface CompetizioneDto {
  id: number
  name: string
  code: string | null
  type: string | null
  emblem: string | null
  area: AreaDto | null
}
