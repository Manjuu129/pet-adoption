import { useParams, Link } from "react-router-dom";
import Navbar from "@/components/Navbar";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Card } from "@/components/ui/card";
import { Heart, MapPin, Calendar, Info, FileText } from "lucide-react";
import pet1 from "@/assets/pet-1.jpg";

const PetProfile = () => {
  const { id } = useParams();

  // Mock data - will be replaced with API call
  const pet = {
    id: "1",
    name: "Max",
    breed: "Golden Retriever",
    age: "2 years",
    gender: "Male",
    weight: "65 lbs",
    location: "San Francisco, CA",
    image: pet1,
    status: "available" as const,
    description:
      "Max is a friendly and energetic Golden Retriever who loves to play fetch and go on long walks. He's great with children and other dogs. Max is house-trained and knows basic commands. He would thrive in an active family environment with a yard where he can run around.",
    healthRecords: [
      { name: "Vaccinations", date: "2024-01-15", status: "Up to date" },
      { name: "Neutered", date: "2023-06-20", status: "Complete" },
      { name: "Microchipped", date: "2023-06-20", status: "Complete" },
    ],
    shelter: {
      name: "Happy Paws Shelter",
      contact: "contact@happypaws.org",
      phone: "(555) 123-4567",
    },
  };

  return (
    <div className="min-h-screen bg-background">
      <Navbar />

      <main className="container mx-auto px-4 py-8">
        <div className="grid lg:grid-cols-3 gap-8">
          {/* Main Content */}
          <div className="lg:col-span-2 space-y-6">
            {/* Image */}
            <div className="relative aspect-video rounded-2xl overflow-hidden shadow-card">
              <img src={pet.image} alt={pet.name} className="h-full w-full object-cover" />
              <div className="absolute top-4 right-4">
                <Badge className="bg-accent text-accent-foreground">Available</Badge>
              </div>
            </div>

            {/* Basic Info */}
            <Card className="p-6 space-y-4">
              <div className="flex items-start justify-between">
                <div>
                  <h1 className="text-4xl font-bold mb-2">{pet.name}</h1>
                  <p className="text-lg text-muted-foreground">
                    {pet.breed} • {pet.age} • {pet.gender}
                  </p>
                </div>
                <Button variant="outline" size="icon" className="rounded-full">
                  <Heart className="h-5 w-5" />
                </Button>
              </div>

              <div className="flex flex-wrap gap-4 text-sm">
                <div className="flex items-center gap-2 text-muted-foreground">
                  <MapPin className="h-4 w-4" />
                  <span>{pet.location}</span>
                </div>
                <div className="flex items-center gap-2 text-muted-foreground">
                  <Info className="h-4 w-4" />
                  <span>Weight: {pet.weight}</span>
                </div>
              </div>

              <div className="pt-4 border-t border-border">
                <h2 className="text-xl font-semibold mb-3">About {pet.name}</h2>
                <p className="text-muted-foreground leading-relaxed">{pet.description}</p>
              </div>
            </Card>

            {/* Health Records */}
            <Card className="p-6">
              <div className="flex items-center gap-2 mb-4">
                <FileText className="h-5 w-5 text-accent" />
                <h2 className="text-xl font-semibold">Health Records</h2>
              </div>
              <div className="space-y-3">
                {pet.healthRecords.map((record, index) => (
                  <div key={index} className="flex items-center justify-between p-4 bg-muted rounded-lg">
                    <div>
                      <p className="font-medium">{record.name}</p>
                      <p className="text-sm text-muted-foreground flex items-center gap-2 mt-1">
                        <Calendar className="h-3 w-3" />
                        {record.date}
                      </p>
                    </div>
                    <Badge variant="secondary">{record.status}</Badge>
                  </div>
                ))}
              </div>
            </Card>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            {/* Adoption CTA */}
            <Card className="p-6 space-y-4 sticky top-20">
              <Button className="w-full" size="lg">
                Apply to Adopt {pet.name}
              </Button>
              <Button variant="outline" className="w-full" asChild>
                <Link to="/login">Schedule a Visit</Link>
              </Button>

              <div className="pt-4 border-t border-border space-y-3">
                <h3 className="font-semibold">Shelter Information</h3>
                <div className="space-y-2 text-sm">
                  <p className="font-medium">{pet.shelter.name}</p>
                  <p className="text-muted-foreground">{pet.shelter.contact}</p>
                  <p className="text-muted-foreground">{pet.shelter.phone}</p>
                </div>
              </div>
            </Card>
          </div>
        </div>
      </main>
    </div>
  );
};

export default PetProfile;
