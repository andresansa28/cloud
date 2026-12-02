export interface RigaClassificaUnificata {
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