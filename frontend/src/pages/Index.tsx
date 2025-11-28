import { Link } from "react-router-dom";
import Navbar from "@/components/Navbar";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Heart, Search, MessageCircle, Shield } from "lucide-react";
import heroImage from "@/assets/hero-image.jpg";

const Index = () => {
  return (
    <div className="min-h-screen bg-background">
      <Navbar />

      {/* Hero Section */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 gradient-primary opacity-5"></div>
        <div className="container mx-auto px-4 py-20 md:py-32">
          <div className="grid md:grid-cols-2 gap-12 items-center">
            <div className="space-y-6 animate-in fade-in slide-in-from-left duration-700">
              <h1 className="text-5xl md:text-6xl lg:text-7xl font-bold leading-tight">
                Find Your{" "}
                <span className="bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent">
                  Perfect
                </span>{" "}
                Companion
              </h1>
              <p className="text-xl text-muted-foreground max-w-lg">
                Connect with adorable pets waiting for their forever homes. Start your adoption journey today and make a difference.
              </p>
              <div className="flex flex-wrap gap-4">
                <Button size="lg" asChild className="text-lg px-8">
                  <Link to="/browse">Browse Pets</Link>
                </Button>
                <Button size="lg" variant="outline" asChild className="text-lg px-8">
                  <Link to="/register">Get Started</Link>
                </Button>
              </div>
            </div>

            <div className="relative animate-in fade-in slide-in-from-right duration-700 delay-200">
              <div className="relative rounded-3xl overflow-hidden shadow-card">
                <img src={heroImage} alt="Happy pets waiting for adoption" className="w-full h-auto" />
                <div className="absolute inset-0 bg-gradient-to-t from-background/80 to-transparent"></div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features Section */}
      <section className="container mx-auto px-4 py-20">
        <div className="text-center mb-16">
          <h2 className="text-4xl font-bold mb-4">How It Works</h2>
          <p className="text-xl text-muted-foreground max-w-2xl mx-auto">
            Our simple, transparent process makes pet adoption easy and secure
          </p>
        </div>

        <div className="grid md:grid-cols-3 gap-8">
          <Card className="p-8 text-center space-y-4 border-0 shadow-card hover:shadow-lg transition-smooth">
            <div className="w-16 h-16 mx-auto rounded-full bg-primary/10 flex items-center justify-center">
              <Search className="h-8 w-8 text-primary" />
            </div>
            <h3 className="text-2xl font-semibold">Browse & Search</h3>
            <p className="text-muted-foreground">
              Explore our extensive database of pets waiting for homes. Filter by breed, age, size, and location to find your perfect match.
            </p>
          </Card>

          <Card className="p-8 text-center space-y-4 border-0 shadow-card hover:shadow-lg transition-smooth">
            <div className="w-16 h-16 mx-auto rounded-full bg-secondary/10 flex items-center justify-center">
              <MessageCircle className="h-8 w-8 text-secondary" />
            </div>
            <h3 className="text-2xl font-semibold">Connect & Chat</h3>
            <p className="text-muted-foreground">
              Chat directly with shelters and owners in real-time. Ask questions, schedule visits, and get to know your future pet.
            </p>
          </Card>

          <Card className="p-8 text-center space-y-4 border-0 shadow-card hover:shadow-lg transition-smooth">
            <div className="w-16 h-16 mx-auto rounded-full bg-accent/10 flex items-center justify-center">
              <Shield className="h-8 w-8 text-accent" />
            </div>
            <h3 className="text-2xl font-semibold">Safe Adoption</h3>
            <p className="text-muted-foreground">
              Complete the adoption process with confidence. Background checks, health records, and secure approvals ensure a safe experience.
            </p>
          </Card>
        </div>
      </section>

      {/* CTA Section */}
      <section className="container mx-auto px-4 py-20">
        <Card className="p-12 md:p-16 text-center space-y-6 gradient-primary border-0 text-white">
          <Heart className="h-16 w-16 mx-auto fill-white" />
          <h2 className="text-4xl md:text-5xl font-bold">Ready to Make a Difference?</h2>
          <p className="text-xl max-w-2xl mx-auto text-white/90">
            Thousands of pets are waiting for loving homes. Your perfect companion is just a click away.
          </p>
          <Button size="lg" variant="outline" asChild className="text-lg px-8 bg-white hover:bg-white/90 text-primary border-0">
            <Link to="/browse">Start Your Journey</Link>
          </Button>
        </Card>
      </section>
    </div>
  );
};

export default Index;
