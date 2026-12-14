// DTO restituiti dal backend Java Spring Boot + MySQL.
// Predisposto per i futuri DTO del backend:
// - StatisticaSquadraDto
// - PrestazioneCalciatoreDto
// - ReportAiDto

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
