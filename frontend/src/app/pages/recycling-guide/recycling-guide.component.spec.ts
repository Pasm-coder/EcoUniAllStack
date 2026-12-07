import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RecyclingGuideComponent } from './recycling-guide.component';

describe('RecyclingGuideComponent', () => {
  let component: RecyclingGuideComponent;
  let fixture: ComponentFixture<RecyclingGuideComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RecyclingGuideComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(RecyclingGuideComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
