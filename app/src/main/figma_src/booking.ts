export type Status = "Pending" | "Accepted" | "Done" | "Cancelled";
export type Role = "CLIENT" | "BARBER";
export const services = [
  {
    name: "Haircut",
    price: 25,
    duration: 30,
    icon: "content_cut",
    detail: "A fresh cut, made for you",
  },
  {
    name: "Beard trim",
    price: 15,
    duration: 20,
    icon: "face",
    detail: "Clean lines. Sharp finish.",
  },
  {
    name: "Haircut + Beard",
    price: 35,
    duration: 45,
    icon: "chair",
    detail: "The complete refresh",
  },
  {
    name: "Kids haircut",
    price: 18,
    duration: 25,
    icon: "child_care",
    detail: "Little ones, big style",
  },
] as const;
export type Booking = {
  id: number;
  client: string;
  phone: string;
  service: number;
  date: string;
  time: string;
  status: Status;
  oldDate?: string;
  oldTime?: string;
  completed?: string;
};
export const sampleDate = "2026-05-14";
export const seed: Booking[] = [
  {
    id: 1,
    client: "Ahmed Ben Salah",
    phone: "20123456",
    service: 2,
    date: sampleDate,
    time: "09:00",
    status: "Pending",
  },
  {
    id: 2,
    client: "Youssef Mansour",
    phone: "98765432",
    service: 1,
    date: sampleDate,
    time: "10:15",
    status: "Pending",
  },
  {
    id: 3,
    client: "Ahmed Ben Salah",
    phone: "20123456",
    service: 0,
    date: sampleDate,
    time: "11:00",
    status: "Accepted",
    oldDate: sampleDate,
    oldTime: "10:00",
  },
  {
    id: 4,
    client: "Karim Trabelsi",
    phone: "55123987",
    service: 0,
    date: sampleDate,
    time: "10:00",
    status: "Accepted",
  },
  {
    id: 5,
    client: "Ahmed Ben Salah",
    phone: "20123456",
    service: 1,
    date: "2026-05-12",
    time: "14:30",
    status: "Done",
    completed: "2026-05-12",
  },
  {
    id: 6,
    client: "Karim Trabelsi",
    phone: "55123987",
    service: 3,
    date: sampleDate,
    time: "15:00",
    status: "Pending",
  },
];
export const minutes = (time: string) => Number(time.slice(0, 2)) * 60 + Number(time.slice(3));
export const endTime = (b: Booking) => {
  const end = minutes(b.time) + services[b.service].duration;
  return `${String(Math.floor(end / 60)).padStart(2, "0")}:${String(end % 60).padStart(2, "0")}`;
};
export function conflictFor(request: Booking, bookings: Booking[]) {
  const start = minutes(request.time),
    end = start + services[request.service].duration;
  return bookings.find(
    (b) =>
      b.id !== request.id &&
      b.status === "Accepted" &&
      b.date === request.date &&
      start < minutes(b.time) + services[b.service].duration &&
      end > minutes(b.time),
  );
}
export const dateLabel = (date: string) =>
  date
    ? new Date(`${date}T12:00:00`).toLocaleDateString("en-GB", {
        weekday: "short",
        day: "numeric",
        month: "short",
      })
    : "Select date";
export const phoneLabel = (phone: string) =>
  `+216 ${phone.slice(0, 2)} ${phone.slice(2, 5)} ${phone.slice(5)}`;
