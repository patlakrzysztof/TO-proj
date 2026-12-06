// Generatory poprawnych danych testowych (zgodnych z walidacją backendu).

const rnd = (min: number, max: number) => Math.floor(Math.random() * (max - min + 1)) + min
const pick = <T,>(arr: readonly T[]) => arr[rnd(0, arr.length - 1)]

const MALE_FIRST = ["Jan", "Piotr", "Tomasz", "Michał", "Krzysztof", "Paweł", "Adam", "Marek", "Kacper", "Wojciech"]
const FEMALE_FIRST = ["Anna", "Maria", "Katarzyna", "Julia", "Zofia", "Magdalena", "Agnieszka", "Natalia", "Ewa", "Ola"]
const LAST = ["Nowak", "Wójcik", "Kamiński", "Lewandowski", "Zieliński", "Szymański", "Dąbrowski", "Mazur", "Krawczyk", "Kaczmarek"]
const SPECIALIZATIONS = ["Kardiologia", "Pediatria", "Dermatologia", "Neurologia", "Ortopedia", "Okulistyka", "Laryngologia", "Interna"]

function feminize(last: string) {
  return last.endsWith("ski") || last.endsWith("cki") ? last.slice(0, -1) + "a" : last
}

/** PESEL z poprawną sumą kontrolną; płeć zgodna z wylosowanym imieniem. */
export function generatePesel(male: boolean): string {
  const year = rnd(1950, 2010)
  const month = rnd(1, 12)
  const day = rnd(1, 28)
  const mm = year >= 2000 ? month + 20 : month
  const digits = [
    Math.floor((year % 100) / 10), year % 10,
    Math.floor(mm / 10), mm % 10,
    Math.floor(day / 10), day % 10,
    rnd(0, 9), rnd(0, 9), rnd(0, 9),
  ]
  const genderDigit = male ? pick([1, 3, 5, 7, 9]) : pick([0, 2, 4, 6, 8])
  digits.push(genderDigit)
  const weights = [1, 3, 7, 9, 1, 3, 7, 9, 1, 3]
  const sum = digits.reduce((acc, d, i) => acc + d * weights[i], 0)
  digits.push((10 - (sum % 10)) % 10)
  return digits.join("")
}

/** Numer PWZ: 7 cyfr, pierwsza (kontrolna) = suma(d_i * i) mod 11, różna od 0 i 10. */
export function generatePwz(): string {
  for (;;) {
    const d = Array.from({ length: 6 }, () => rnd(0, 9))
    const control = d.reduce((acc, digit, i) => acc + digit * (i + 1), 0) % 11
    if (control >= 1 && control <= 9) return `${control}${d.join("")}`
  }
}

function person() {
  const male = Math.random() < 0.5
  const last = pick(LAST)
  return {
    male,
    firstName: male ? pick(MALE_FIRST) : pick(FEMALE_FIRST),
    lastName: male ? last : feminize(last),
  }
}

export function samplePatient() {
  const p = person()
  return { firstName: p.firstName, lastName: p.lastName, pesel: generatePesel(p.male) }
}

export function sampleDoctor() {
  const p = person()
  return { firstName: p.firstName, lastName: p.lastName, pwz: generatePwz(), specialization: pick(SPECIALIZATIONS) }
}

export function sampleOffice() {
  return { number: `${rnd(0, 4)}-${rnd(1, 30)}` }
}
