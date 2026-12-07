import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CollectionRequestsComponent } from './collection-requests.component';

describe('CollectionRequestsComponent', () => {
  let component: CollectionRequestsComponent;
  let fixture: ComponentFixture<CollectionRequestsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CollectionRequestsComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(CollectionRequestsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
